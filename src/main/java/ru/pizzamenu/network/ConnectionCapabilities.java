package ru.pizzamenu.network;

/** Connection notification follows the handshake; it must preserve negotiated features. */
public final class ConnectionCapabilities {
    private volatile boolean commands,anchors;
    public void commandSupport(boolean enabled){commands=enabled;}
    public void anchorSupport(boolean enabled){anchors=enabled;}
    public void connected(boolean integrated,boolean enderPresent){if(integrated){commands=true;anchors=enderPresent;}}
    public void disconnected(){commands=false;anchors=false;}
    public boolean commands(){return commands;}
    public boolean anchors(){return anchors;}
}
