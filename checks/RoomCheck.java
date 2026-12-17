package dev.nidhish.signalduel;

import org.json.JSONObject;

public class RoomCheck {
    public static void main(String[] args) throws Exception {
        Duel host=new Duel(), guest=new Duel();
        try {
            JSONObject room=host.exchange(new JSONObject().put("action","create"));
            JSONObject join=new JSONObject().put("action","join").put("ip",room.getString("ip"));
            try {
                guest.exchange(join.put("code","000000"));
                throw new AssertionError("wrong code accepted");
            } catch(java.io.IOException expected) {}
            JSONObject player=guest.exchange(join.put("code",room.getString("code")));
            if(player.getInt("side")!=1)throw new AssertionError();
            Thread.sleep(4050);
            for(int i=0;i<3;i++){
                guest.exchange(player.put("action","fire").put("hit",true));
                Thread.sleep(240);
            }
            JSONObject result=host.exchange(new JSONObject().put("action","sync"));
            if(result.getInt("rival")!=1||result.getLong("down")<=0)throw new AssertionError();
            System.out.println("Room, code rejection, guest shots and respawn passed");
        } finally {host.close();guest.close();}
    }
}
