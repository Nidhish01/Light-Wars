package dev.nidhish.signalduel;

import java.io.*;
import java.net.*;
import java.util.*;
import org.json.JSONObject;

final class Duel {
    static final int PORT=39457;
    volatile ServerSocket listener;
    InetAddress address;
    String pin,guest;
    long start;
    final int[] hp={3,3}, score={0,0};
    final long[] ready=new long[2], last=new long[2];

    void close(){
        ServerSocket old=listener;
        listener=null;
        if(old!=null)try{old.close();}catch(IOException ignored){}
    }

    void host() throws Exception {
        close();
        InetAddress local=null;
        for(NetworkInterface net:Collections.list(NetworkInterface.getNetworkInterfaces())){
            if(!net.isUp()||net.isLoopback())continue;
            for(InetAddress a:Collections.list(net.getInetAddresses()))
                if(a instanceof Inet4Address && a.isSiteLocalAddress() &&
                   (local==null||net.getName().startsWith("wlan")))local=a;
        }
        if(local==null)throw new IOException();
        address=local;
        ServerSocket server=new ServerSocket();
        server.setReuseAddress(true);
        server.bind(new InetSocketAddress(local,PORT));
        synchronized(this){
            pin=String.valueOf(100000+new java.security.SecureRandom().nextInt(900000));
            guest=null;start=0;
            Arrays.fill(score,0);Arrays.fill(hp,3);Arrays.fill(ready,0);Arrays.fill(last,0);
            listener=server;
        }
        new Thread(()->{
            while(listener==server){
                try(Socket s=server.accept()){
                    s.setSoTimeout(1500);
                    JSONObject q=new JSONObject(new DataInputStream(s.getInputStream()).readUTF());
                    synchronized(this){
                        if(server!=listener)return;
                        JSONObject out=play(q,1);
                        new DataOutputStream(s.getOutputStream()).writeUTF(out.toString());
                    }
                }catch(Exception ignored){}
            }
        },"room").start();
    }

    JSONObject exchange(JSONObject q)throws Exception{
        String action=q.getString("action");
        if(action.equals("create"))host();
        if(action.equals("join")){
            close();
            String ip=q.getString("ip").trim();
            if(!ip.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))throw new IOException();
            address=InetAddress.getByName(ip);
            if(!address.isSiteLocalAddress())throw new IOException();
        }
        if(listener!=null)return play(q,0);
        try(Socket s=new Socket()){
            s.connect(new InetSocketAddress(address,PORT),2000);
            s.setSoTimeout(2000);
            new DataOutputStream(s.getOutputStream()).writeUTF(q.toString());
            return new JSONObject(new DataInputStream(s.getInputStream()).readUTF());
        }
    }

    synchronized JSONObject play(JSONObject q,int side)throws Exception{
        String action=q.getString("action");
        long now=System.nanoTime()/1000000;
        if(side==1){
            if(!pin.equals(q.optString("code")))throw new IOException();
            if(action.equals("join")&&guest==null){
                guest=UUID.randomUUID().toString();
                start=now+4000;
            }else if(guest==null||!guest.equals(q.optString("token")))throw new IOException();
        }
        int other=1-side;
        if(action.equals("fire")&&start!=0&&now>=start&&now-start<60000&&
           now>=ready[side]&&now-last[side]>=200){
            last[side]=now;
            if(q.optBoolean("hit")&&now>=ready[other]&&--hp[other]==0){
                hp[other]=3;score[side]++;ready[other]=now+3000;
            }
        }
        return new JSONObject().put("code",pin).put("side",side)
            .put("ip",address.getHostAddress()).put("token",side==1?guest:"local")
            .put("elapsed",start==0?JSONObject.NULL:now-start)
            .put("score",score[side]).put("rival",score[other]).put("hp",hp[side])
            .put("down",Math.max(0,ready[side]-now));
    }
}
