package dev.zxter.soulgraves.mixin;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import net.minecraft.core.lang.Language;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Language.class)
abstract class GraveLanguageMixin {
    @Shadow @Final protected Properties entries;
    @Shadow public abstract String getId();

    // BTA loads non-default languages from external packs. Fill in missing mod entries.
    @Inject(method="<init>", at=@At("RETURN"))
    private void addGraveTranslations(CallbackInfo ci) {
        if (!"ru".equalsIgnoreCase(getId().split("[-_]")[0])) return;
        for (String file : new String[]{"tile.lang", "messages.lang"}) {
            try (var input = Language.class.getResourceAsStream("/assets/soulgraves/lang/ru_RU/" + file);
                 var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                var defaults = new Properties();
                defaults.load(reader);
                defaults.forEach(entries::putIfAbsent);
            } catch (IOException e) { throw new UncheckedIOException(e); }
        }
    }
}
