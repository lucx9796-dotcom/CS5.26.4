package br.com.irmandade.imdd.dynamic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.function.Predicate;

/**
 * A partir da 26.4, requires() só aceita checagem de permissão. As condições de dinâmica
 * passam a ser conferidas na hora de executar o comando (e os subcomandos).
 */
public final class CommandGate {
    private CommandGate() {}

    public static LiteralArgumentBuilder<CommandSourceStack> when(Predicate<CommandSourceStack> condition,
                                                                  LiteralArgumentBuilder<CommandSourceStack> builder) {
        return (LiteralArgumentBuilder<CommandSourceStack>) copy(condition, builder.build());
    }

    private static ArgumentBuilder<CommandSourceStack, ?> copy(Predicate<CommandSourceStack> condition,
                                                               CommandNode<CommandSourceStack> node) {
        ArgumentBuilder<CommandSourceStack, ?> out = node.createBuilder();
        Command<CommandSourceStack> command = node.getCommand();
        if (command != null) {
            out.executes(ctx -> {
                if (condition.test(ctx.getSource())) return command.run(ctx);
                ctx.getSource().sendFailure(Component.literal("Esse comando não está disponível na dinâmica atual."));
                return 0;
            });
        }
        for (CommandNode<CommandSourceStack> child : node.getChildren()) out.then(copy(condition, child));
        return out;
    }
}
