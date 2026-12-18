package de.groupchat.fabric;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;

/**
 * Removes GroupChat subcommands from tab completion that the requesting player may not run.
 */
public final class SuggestionFilter {
    private SuggestionFilter() {
    }

    public static CompletableFuture<Suggestions> computeSuggestions(SuggestionBox.Result result) {
        ParseResults<SuggestionContext> parse = result.parseResults();
        CommandContextBuilder<SuggestionContext> context = parse.getContext();
        List<ParsedCommandNode<SuggestionContext>> nodes = context.getNodes();
        String root = nodes.isEmpty() ? "" : nodes.getFirst().getNode().getName();
        if (!root.equals("gc") && !root.equals("groupchat")) {
            return result.computeSuggestions();
        }

        SuggestionContext source = context.getSource();
        CommandNode<SuggestionContext> parent = context.findSuggestionContext(parse.getReader().getTotalLength()).parent;
        Set<String> hidden = parent.getChildren().stream()
                .filter(node -> node instanceof LiteralCommandNode && !node.canUse(source))
                .map(CommandNode::getName)
                .collect(Collectors.toSet());
        if (hidden.isEmpty()) {
            return result.computeSuggestions();
        }
        return result.computeSuggestions().thenApply(suggestions -> new Suggestions(
                suggestions.getRange(),
                suggestions.getList().stream().filter(suggestion -> !hidden.contains(suggestion.getText())).toList()));
    }
}
