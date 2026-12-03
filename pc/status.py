"""Opt-in single-thread Codex indicator. Never saves transcript text or tool arguments.

Current local transcript metadata is an implementation detail, NOT a stable API.
Unknown/quiet state fails to red. No network listener, no credentials, no hooks bypass.
"""
from pathlib import Path
import ctypes, datetime, json, os, re, subprocess, sys, time, uuid

ROOT=Path(os.environ.get('LOCALAPPDATA',str(Path.home()))) / 'AdbLink'
ROOT.mkdir(parents=True,exist_ok=True)
CONFIG=ROOT/'phone.json'
_config=json.loads(CONFIG.read_text(encoding='utf-8')) if CONFIG.exists() else {}
ADB=Path(_config.get('adb','adb'))
ENDPOINT=_config.get('endpoint','')
SERIAL=_config.get('serial','')
COMPONENT='org.codex.workstatus/.StatusService'
ACTIVE=ROOT/'active.json'
CONTROL=ROOT/'control.json'
HEALTH=ROOT/'health.json'
FLAGS=getattr(subprocess,'CREATE_NO_WINDOW',0)
REASONS={'blue':'working','purple':'foreground','yellow':'question','red':'stopped'}

def read(path):
    try:return json.loads(path.read_text(encoding='utf-8'))
    except (OSError,ValueError):return {}

def write(path,data):
    tmp=path.with_suffix('.'+str(os.getpid())+'.tmp')
    tmp.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf-8')
    tmp.replace(path)

def adb(*args):
    p=subprocess.run([str(ADB),'-s',ENDPOINT,*args],capture_output=True,encoding='utf-8',errors='replace',timeout=12,creationflags=FLAGS)
    if p.returncode:raise RuntimeError('ADB no disponible')
    return p.stdout.strip()

def verified():return bool(ENDPOINT and SERIAL) and adb('shell','getprop','ro.serialno')==SERIAL

class State:
    def __init__(self):self.color='blue';self.reason=REASONS['blue'];self.pending=False;self.active=True;self.ended=False;self.progress=time.monotonic();self.last_user_time=''
    def set(self,color,reason=None):
        self.color=color;self.reason=reason or REASONS[color];self.pending=color=='yellow';self.progress=time.monotonic()
        if color in ('blue','purple'):self.active=True;self.ended=False
        elif color=='red':self.active=False
    def event(self,j):
        if j.get('type')=='response_item':
            # Discriminators only: never inspect tool names, arguments, message text or output.
            if self.active and not self.pending and (j.get('payload') or {}).get('type') in ('custom_tool_call','custom_tool_call_output','function_call','function_call_output','reasoning'):
                self.progress=time.monotonic()
                if self.color=='red' and self.reason=='no_activity':self.set('blue')
            return
        if j.get('type')!='event_msg':return
        p=j.get('payload',{});kind=p.get('type')
        if kind=='task_started':self.active=True;self.set('blue')
        elif kind in ('task_complete','turn_aborted','turn_complete','error'):
            self.active=False;self.ended=True
            if not self.pending:self.set('red','stopped')
        elif kind=='token_count':
            limits=p.get('rate_limits') or {}
            if isinstance(limits,dict) and limits.get('rate_limit_reached_type'):
                self.active=False;self.ended=True;self.set('red','limit')
        elif kind=='item_completed':
            it=p.get('item') or {};typ=it.get('type')
            # Only discriminators; never inspect content, raw reasoning, commands or results.
            if typ=='UserMessage':
                self.last_user_time=j.get('timestamp','');self.active=True;self.set('blue')
            elif typ in ('RequestUserInput','UserInputRequest'):
                self.set('yellow')
            elif typ=='AgentMessage' and it.get('phase')=='final':
                self.active=False;self.ended=True
                if not self.pending:self.set('red')
            elif self.active and not self.pending and typ in ('Reasoning','CommandExecution','AgentMessage','FileChange','Extension','McpToolCall','DynamicToolCall'):
                self.progress=time.monotonic()
                if self.color!='purple':self.set('blue')
    def expire(self):
        if self.color in ('blue','purple') and time.monotonic()-self.progress>180:
            self.color='red';self.reason='no_activity'

def resolve_thread():
    thread=os.environ.get('CODEX_THREAD_ID') or os.environ.get('CODEX_SESSION_ID','')
    if not re.fullmatch(r'[0-9a-f-]{36}',thread):raise RuntimeError('Falta el identificador de este chat')
    files=list((Path.home()/'.codex/sessions').rglob('*'+thread+'*.jsonl'))
    if len(files)!=1:raise RuntimeError('No se pudo identificar solo este chat')
    return thread,files[0].resolve()

def send(state,arm=False):
    args=['shell','am','start-foreground-service' if arm else 'broadcast','-n',COMPONENT if arm else 'org.codex.workstatus/.UpdateReceiver','--es','state',state.color,'--es','reason',state.reason]
    if arm:args+=['--ez','arm','true']
    else:args+=['--receiver-foreground']
    if state.color=='red':args+=['--ez','finish','true']
    result=adb(*args)
    if 'Error' in result or 'Exception' in result:raise RuntimeError('No se pudo actualizar el indicador')
    if not arm and 'result=2' in result:
        recovery=['shell','am','start-foreground-service','-n',COMPONENT,'--ez','recover','true','--es','state',state.color,'--es','reason',state.reason]
        result=adb(*recovery)
        if 'Error' in result or 'Exception' in result:raise RuntimeError('No se pudo recuperar el indicador tras perder señal')
        return
    if not arm and 'result=1' not in result:raise RuntimeError('Indicador oculto o detenido; se respeta la elección')

def watch():
    # One relay for one physical phone. Changing the selected session never scans other chat content.
    kernel=ctypes.WinDLL('kernel32',use_last_error=True)
    kernel.CreateMutexW.restype=ctypes.c_void_p
    mutex=kernel.CreateMutexW(None,False,'Local\\CodexPhoneStatusRelay')
    if ctypes.get_last_error()==183:return
    generation=None;control_rev=None;stream=None;state=State();last_send=0;last_verify=0;arm=False;sent_state=None
    while True:
        try:
            cfg=read(ACTIVE)
            if not cfg.get('enabled'):break
            if cfg.get('generation')!=generation:
                if stream:stream.close()
                path=Path(cfg['transcript']).resolve()
                sessions=(Path.home()/'.codex/sessions').resolve()
                if not path.is_relative_to(sessions) or cfg['thread'] not in path.name:raise RuntimeError('Ruta de chat no valida')
                stream=path.open('rb');stream.seek(0,2)
                generation=cfg['generation'];control_rev=None;state=State();arm=not cfg.get("armed",False);last_send=0;sent_state=None
            # Only complete JSONL records. Retain the offset if the writer is midway through a line.
            for _ in range(500):
                pos=stream.tell();line=stream.readline()
                if not line or not line.endswith(b'\n'):stream.seek(pos);break
                try:state.event(json.loads(line))
                except (ValueError,TypeError):pass
            ctl=read(CONTROL)
            if ctl.get('generation')==generation and ctl.get('revision')!=control_rev:
                control_rev=ctl.get('revision')
                # A reply arriving between the explicit question and this poll wins.
                if ctl.get('state') in REASONS and ctl.get('at','')>=state.last_user_time:state.set(ctl['state'])
            state.expire()
            if time.monotonic()-last_send>=20 or sent_state!=(state.color,state.reason):
                if time.monotonic()-last_verify>=60:
                    if not verified():raise RuntimeError('Identidad del movil no verificada')
                    last_verify=time.monotonic()
                send(state,arm);arm=False;last_send=time.monotonic();sent_state=(state.color,state.reason)
                write(HEALTH,{'time':datetime.datetime.now(datetime.timezone.utc).isoformat(),'pid':os.getpid(),'state':state.color,'reason':state.reason,'phoneVerified':True,'thread':cfg['thread'],'generation':generation})
                if state.ended and state.color=='red':
                    latest=read(ACTIVE)
                    if latest.get('generation')==generation:
                        latest['enabled']=False;write(ACTIVE,latest)
                    break
        except Exception as e:
            # No exception bodies or subprocess contents, which might contain sensitive text.
            write(HEALTH,{'time':datetime.datetime.now(datetime.timezone.utc).isoformat(),'pid':os.getpid(),'state':'unknown','errorType':type(e).__name__})
        time.sleep(2)
    if stream:stream.close()
    try:
        if verified():state.set('red');send(state)
    except Exception:pass
    kernel.CloseHandle(ctypes.c_void_p(mutex))

def main():
    command=sys.argv[1] if len(sys.argv)>1 else 'status'
    if command=='configure':
        import argparse,ipaddress
        parser=argparse.ArgumentParser();parser.add_argument('command');parser.add_argument('--endpoint',required=True);parser.add_argument('--serial',required=True);parser.add_argument('--adb',default='adb');args=parser.parse_args()
        host,port=args.endpoint.rsplit(':',1);ip=ipaddress.ip_address(host)
        if not (ip.is_loopback or ip in ipaddress.ip_network('100.64.0.0/10')) or not 1<=int(port)<=65535:raise RuntimeError('Usa loopback o una dirección privada de Tailscale')
        if not re.fullmatch(r'[A-Za-z0-9._:-]{1,100}',args.serial):raise RuntimeError('Número de serie no válido')
        write(CONFIG,{'adb':args.adb,'endpoint':args.endpoint,'serial':args.serial});print('Configuración local guardada. No incluye claves de ADB.');return
    if command=='watch':watch();return
    if command=='start':
        if not verified():raise RuntimeError('Telefono incorrecto')
        thread,path=resolve_thread();cfg={'enabled':True,'thread':thread,'transcript':str(path),'generation':str(uuid.uuid4()),'armed':True};send(State(),True);write(ACTIVE,cfg)
        subprocess.Popen([sys.executable,str(Path(__file__).resolve()),'watch'],stdin=subprocess.DEVNULL,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,creationflags=FLAGS|subprocess.DETACHED_PROCESS)
        print('Indicador enlazado solo a este chat.');return
    if command in REASONS:
        cfg=read(ACTIVE);thread,_=resolve_thread()
        if cfg.get('thread')!=thread:raise RuntimeError('El indicador pertenece a otro chat; inicia esta sesion primero')
        write(CONTROL,{'generation':cfg['generation'],'revision':str(uuid.uuid4()),'state':command,'at':datetime.datetime.now(datetime.timezone.utc).isoformat(timespec='milliseconds').replace('+00:00','Z')})
        instant=State();instant.set(command);send(instant)
        print('Estado solicitado: '+command);return
    if command=='stop':
        cfg=read(ACTIVE);thread,_=resolve_thread()
        if cfg.get('thread')!=thread:raise RuntimeError('El indicador pertenece a otro chat')
        cfg['enabled']=False;write(ACTIVE,cfg);print('Rele detenido.');return
    if command=='status':print(json.dumps(read(HEALTH),ensure_ascii=False));return
    raise RuntimeError('Comando no valido')

if __name__=='__main__':main()
