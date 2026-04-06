package com.app.eveninglive.agora.token;

public interface PackableEx extends Packable {
    void unmarshal(ByteBuf in);
}
