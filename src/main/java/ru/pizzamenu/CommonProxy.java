package ru.pizzamenu;

import ru.pizzamenu.anchor.AnchorWire;
import ru.pizzamenu.dimension.DimensionAccessWire;
import ru.pizzamenu.player.PlayerRecord;
import ru.pizzamenu.profile.ProfileWire;
import ru.pizzamenu.share.ShareWire;

public class CommonProxy {
    public void toolboxFeatures(boolean supported){}
    public void shareFeatures(boolean supported){}
    public void share(ShareWire.Packet packet){}
    public void dimensionFeatures(boolean supported){}
    public void dimensionAccess(DimensionAccessWire.Reply reply){}
    public void skinFeatures(boolean supported){}
    public void profileFeatures(boolean supported){}
    public void profile(ProfileWire.Reply reply){}
    public void calculator(String expression){}
    public void init() { }
    public void remoteFeatures(boolean available){}
    public void roster(long token,java.util.List<PlayerRecord> players){}
    public void anchorFeatures(boolean supported){}
    public void anchors(AnchorWire.Reply reply){}
}
