"""Dependency-free Android build. Signing material is supplied outside the repository."""
from pathlib import Path
import argparse,os,subprocess,zipfile,hashlib,json,shutil
p=argparse.ArgumentParser();p.add_argument('--sdk',default=os.environ.get('ANDROID_HOME'));p.add_argument('--jdk',default=os.environ.get('JAVA_HOME'));p.add_argument('--keystore');p.add_argument('--alias');p.add_argument('--password-env');args=p.parse_args()
if not args.sdk or not args.jdk:p.error('Set ANDROID_HOME and JAVA_HOME or pass --sdk and --jdk')
R=Path(__file__).parent.resolve();src=R/'android';out=R/'build';out.mkdir(exist_ok=True)
sdk=Path(args.sdk);jdk=Path(args.jdk);tools=sdk/'build-tools/36.0.0';jar=sdk/'platforms/android-36/android.jar'
env=dict(os.environ,JAVA_HOME=str(jdk))
def run(values):
 r=subprocess.run([str(x) for x in values],cwd=src,env=env,capture_output=True,encoding='utf-8',errors='replace',timeout=120)
 if r.returncode:raise RuntimeError('Build failed: '+str(values[0])+'\n'+r.stderr[-3000:])
 return r.stdout
for name in ['classes','generated']:
 target=out/name
 if target.exists():shutil.rmtree(target)
 target.mkdir()
run([tools/'aapt2.exe' if os.name=='nt' else tools/'aapt2','compile','--dir',src/'res','-o',out/'compiled.zip'])
aapt=tools/('aapt2.exe' if os.name=='nt' else 'aapt2');run([aapt,'link','-o',out/'resources.apk','--manifest',src/'AndroidManifest.xml','-I',jar,out/'compiled.zip','--java',out/'generated'])
run([jdk/'bin'/('javac.exe' if os.name=='nt' else 'javac'),'-encoding','UTF-8','-source','17','-target','17','-classpath',jar,'-d',out/'classes',*src.glob('*.java'),*(out/'generated').rglob('*.java')])
run([tools/('d8.bat' if os.name=='nt' else 'd8'),'--lib',jar,'--output',out,*(out/'classes').rglob('*.class')])
with zipfile.ZipFile(out/'resources.apk') as resources,zipfile.ZipFile(out/'unsigned.apk','w') as target:
 for name in resources.namelist():target.writestr(name,resources.read(name),compress_type=zipfile.ZIP_STORED if name=='resources.arsc' else zipfile.ZIP_DEFLATED)
 target.write(out/'classes.dex','classes.dex',compress_type=zipfile.ZIP_DEFLATED)
run([tools/('zipalign.exe' if os.name=='nt' else 'zipalign'),'-f','4',out/'unsigned.apk',out/'aligned.apk'])
apk=out/'aligned.apk'
if args.keystore:
 if not args.alias or not args.password_env or not os.environ.get(args.password_env):p.error('Signing needs --alias and a populated --password-env')
 apk=out/'ADB-Link-0.1.0-beta.2.apk';signer=tools/('apksigner.bat' if os.name=='nt' else 'apksigner')
 run([signer,'sign','--ks',args.keystore,'--ks-key-alias',args.alias,'--ks-pass','env:'+args.password_env,'--out',apk,out/'aligned.apk']);proof=run([signer,'verify','--verbose','--print-certs',apk]);(out/'signature.txt').write_text(proof,encoding='utf-8')
print(json.dumps({'apk':str(apk),'sha256':hashlib.sha256(apk.read_bytes()).hexdigest(),'signed':bool(args.keystore)}))
