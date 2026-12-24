package net.darkhax.bookshelf.registry;

import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;

import org.apache.logging.log4j.Logger;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.commands.synchronization.ArgumentTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Tuple;

public class CommandRegistry {
    
    /**
     * A logger instance used for outputting info and debug info.
     */
    private final Logger logger;
    
    private final List<LiteralArgumentBuilder<CommandSourceStack>> commands;
    private final Map<String, Tuple<Class, ArgumentSerializer>> commandArguments;
    
    public CommandRegistry(Logger logger) {
        
        this.logger = logger;
        this.commands = NonNullList.create();
        this.commandArguments = new HashMap<>();
    }
    
    public void initialize () {
        
        if (!this.commands.isEmpty()) {
            
            CommandRegistrationCallback.EVENT.register( (dispatcher, dedicated) -> this.registerCommands(dispatcher));
        }
        
        if (!this.commandArguments.isEmpty()) {
            
            this.registerCommandArguments();
        }
    }
    
    /**
     * @deprecated The static instantiation of commands seems to make some mixin mods very
     *             unhappy. As a result this approach to registering commands has been
     *             deprecated and will be removed in future updates.
     */
    @Deprecated
    public LiteralArgumentBuilder<CommandSourceStack> registerCommand (LiteralArgumentBuilder<CommandSourceStack> command) {
        
        this.logger.error("Registered a command using a deprecated method. This will cause errors! {}", command);
        this.commands.add(command);
        return command;
    }
    
    private void registerCommands (CommandDispatcher<CommandSourceStack> dispatcher) {
        
        if (!this.commands.isEmpty()) {
            
            this.logger.info("Registering {} commands. This mod is using a deprecated system!", this.commands.size());
            for (final LiteralArgumentBuilder<CommandSourceStack> command : this.commands) {
                
                dispatcher.register(command);
            }
        }
    }
    
    public List<LiteralArgumentBuilder<CommandSourceStack>> getCommands () {
        
        return ImmutableList.copyOf(this.commands);
    }
    
    public <T extends ArgumentType<?>> void registerCommandArgument (String name, Class<T> clazz, ArgumentSerializer<T> serializer) {
        
        this.commandArguments.put(name, new Tuple<>(clazz, serializer));
    }
    
    private void registerCommandArguments () {
        
        this.logger.info("Registering {} command argument types.", this.commandArguments.size());
        
        for (final Entry<String, Tuple<Class, ArgumentSerializer>> entry : this.commandArguments.entrySet()) {
            
            ArgumentTypes.register(entry.getKey(), entry.getValue().getA(), entry.getValue().getB());
        }
    }
}
