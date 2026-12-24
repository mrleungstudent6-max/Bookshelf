package net.darkhax.bookshelf.entity;

import com.mojang.authlib.GameProfile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;

public class BookshelfFakePlayer extends FakePlayer {
    
    public BookshelfFakePlayer(ServerLevel world, GameProfile name) {
        
        super(world, name);
        this.abilities.invulnerable = true;
    }
    
    @Override
    public boolean canBeAffected (MobEffectInstance effectToTest) {
        
        return false;
    }
}
