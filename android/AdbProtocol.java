package org.codex.workstatus;
import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;

/** Read-only handshake: sends no private keys, authorization or shell commands. */
final class AdbProtocol {
  static final int CNXN=0x4e584e43,AUTH=0x48545541;
  static boolean probe(int port){
    try(Socket s=new Socket()){
      s.connect(new InetSocketAddress("127.0.0.1",port),350);s.setSoTimeout(700);
      byte[] payload="host::\0".getBytes(StandardCharsets.UTF_8);int checksum=0;for(byte b:payload)checksum+=b&255;
      ByteBuffer header=ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN);
      header.putInt(CNXN).putInt(0x01000000).putInt(4096).putInt(payload.length).putInt(checksum).putInt(CNXN^0xffffffff);
      s.getOutputStream().write(header.array());s.getOutputStream().write(payload);
      DataInputStream in=new DataInputStream(s.getInputStream());byte[] response=new byte[24];in.readFully(response);header=ByteBuffer.wrap(response).order(ByteOrder.LITTLE_ENDIAN);
      int type=header.getInt(),arg0=header.getInt();header.getInt();int length=header.getInt(),expected=header.getInt(),magic=header.getInt();
      if((type!=AUTH&&type!=CNXN)||magic!=(type^0xffffffff)||length<1||length>4096||(type==AUTH&&(arg0!=1||length!=20)))return false;
      byte[] body=new byte[length];in.readFully(body);checksum=0;for(byte b:body)checksum+=b&255;
      // We announce protocol 1.0, whose payload checksum is mandatory.
      return checksum==expected;
    }catch(Exception e){return false;}
  }
}
