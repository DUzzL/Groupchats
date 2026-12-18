package de.groupchat.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.suggestion.Suggestions;
import de.groupchat.fabric.SuggestionFilter;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.server.network.ServerCommandSuggestionsProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerCommandSuggestionsProvider.class)
abstract class ServerCommandSuggestionsProviderMixin {
    @WrapOperation(
            method = "tryProcessRequest",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/commands/SuggestionBox$Result;computeSuggestions()Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Suggestions> groupchat$filterSuggestions(
            SuggestionBox.Result result, Operation<CompletableFuture<Suggestions>> original) {
        return SuggestionFilter.computeSuggestions(result);
    }
}
