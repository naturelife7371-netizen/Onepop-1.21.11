package rina.onepop.club.client.module.misc;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
@Registry(name = "Chat Suffix", tag = "ChatSuffix", description = "Send at end message the custom client suffix.", category = ModuleCategory.MISC)
public class ModuleChatSuffix extends Module { public ModuleChatSuffix(){} }
