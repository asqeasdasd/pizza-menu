package ru.pizzamenu.player;

public final class PlayerRecord {
    public String uuid,name;
    public String texture="",signature="";
    public static PlayerRecord from(com.mojang.authlib.GameProfile profile){PlayerRecord player=new PlayerRecord(profile.getId().toString(),profile.getName());for(com.mojang.authlib.properties.Property property:profile.getProperties().get("textures")){player.texture=property.getValue();player.signature=property.hasSignature()?property.getSignature():"";break;}return player;}
    public com.mojang.authlib.GameProfile profile(){com.mojang.authlib.GameProfile profile=new com.mojang.authlib.GameProfile(java.util.UUID.fromString(uuid),name);if(texture!=null&&!texture.isEmpty())profile.getProperties().put("textures",signature!=null&&!signature.isEmpty()?new com.mojang.authlib.properties.Property("textures",texture,signature):new com.mojang.authlib.properties.Property("textures",texture));return profile;}
    public PlayerRecord(String uuid,String name){this.uuid=uuid;this.name=name;}
    public boolean valid(){
        if(texture==null)texture="";if(signature==null)signature="";if(texture.length()>16384||signature.length()>4096)return false;
        if(name==null||!name.matches("[A-Za-z0-9_]{1,16}"))return false;
        try{java.util.UUID.fromString(uuid);return true;}catch(RuntimeException e){return false;}
    }
}
