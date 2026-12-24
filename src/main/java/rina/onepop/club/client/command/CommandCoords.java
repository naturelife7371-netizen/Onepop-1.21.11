package rina.onepop.club.client.command;
import rina.onepop.club.api.command.Command;
import rina.onepop.club.api.util.chat.ChatUtil;
public class CommandCoords extends Command {
    public CommandCoords() { super(new String[] {"coords","c"}, "Copies your coordinates to the clipboard"); }
    @Override public String setSyntax() { return "coords/c || coords/c name"; }
    @Override public void onCommand(String[] args) {
        if (rina.onepop.club.Onepop.MC.player == null) { ChatUtil.print("No player."); return; }
        String coords = (int)rina.onepop.club.Onepop.MC.player.getX()+", "+(int)rina.onepop.club.Onepop.MC.player.getY()+", "+(int)rina.onepop.club.Onepop.MC.player.getZ();
        ChatUtil.print("Coords: " + coords);
    }
}
