package ru.pizzamenu;

import ru.pizzamenu.anchor.AnchorWire;
import ru.pizzamenu.dimension.DimensionAccessWire;
import ru.pizzamenu.player.PlayerRecord;
import ru.pizzamenu.profile.ProfileWire;
import ru.pizzamenu.share.ShareWire;

public class CommonProxy {
    public void pizzaMenu() {}
    public Object trash(net.minecraft.entity.player.EntityPlayer player) { return null; }
    public void playerSkins(net.minecraft.network.INetHandler sender, ru.pizzamenu.player.PlayerSkinsWire.Reply reply) {}
    public void negotiated(ru.pizzamenu.network.ConnectionCapabilities capabilities) {}
    public void share(ShareWire.Packet packet){}
    public void dimensionAccess(net.minecraft.network.INetHandler connection, DimensionAccessWire.Reply reply){}
    public void profile(ProfileWire.Reply reply){}
    public void calculator(String expression){}
    public void init() { }
    public void roster(long token,java.util.List<PlayerRecord> players){}
    public void anchors(AnchorWire.Reply reply){}
}
