package org.codex.workstatus;
import java.io.*;import java.net.*;import java.nio.*;import java.util.concurrent.*;
public final class ProtocolCheck {
  static int checks;
  static boolean serve(int command,int arg,int length,int checksum,int magic,byte[] body)throws Exception{
    try(ServerSocket server=new ServerSocket(0,1,InetAddress.getLoopbackAddress())){
      FutureTask<Void> task=new FutureTask<>(()->{try(Socket s=server.accept()){s.setSoTimeout(1500);DataInputStream in=new DataInputStream(s.getInputStream());byte[] h=new byte[24];in.readFully(h);int n=ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN).getInt(12);if(n<0||n>4096)throw new IOException();in.readFully(new byte[n]);ByteBuffer r=ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN);r.putInt(command).putInt(arg).putInt(0).putInt(length).putInt(checksum).putInt(magic);s.getOutputStream().write(r.array());s.getOutputStream().write(body);}return null;});new Thread(task).start();boolean value=AdbProtocol.probe(server.getLocalPort());task.get(3,TimeUnit.SECONDS);return value;
    }
  }
  static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;System.out.println("PASS "+name);}
  public static void main(String[] args)throws Exception{
    int a=AdbProtocol.AUTH,c=AdbProtocol.CNXN;byte[] token=new byte[20];java.util.Arrays.fill(token,(byte)7);
    check(serve(a,1,20,140,a^0xffffffff,token),"AUTH token accepted without authentication");
    check(serve(c,0x01000000,3,200,c^0xffffffff,new byte[]{'d','d',0}),"CNXN payload accepted");
    check(!serve(a,1,20,141,a^0xffffffff,token),"wrong checksum rejected");
    check(!serve(a,1,20,140,0,token),"wrong magic rejected");
    check(!serve(a,2,20,140,a^0xffffffff,token),"signature request is not a token response");
    check(!serve(a,1,5000,0,a^0xffffffff,new byte[0]),"oversized payload rejected");
    check(!serve(a,1,-1,0,a^0xffffffff,new byte[0]),"negative length rejected");
    check(!serve(a,1,20,140,a^0xffffffff,new byte[3]),"truncated payload rejected");
    check(!serve(42,1,20,140,42^0xffffffff,token),"other protocol rejected");
    check(!AdbProtocol.probe(1),"closed port is not ADB");System.out.println("OK "+checks+" protocol checks");
  }
}
