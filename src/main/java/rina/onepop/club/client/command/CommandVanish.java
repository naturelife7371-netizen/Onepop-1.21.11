package rina.onepop.club.client.command;
import rina.onepop.club.api.command.Command;
public class CommandVanish extends Command {
    public CommandVanish() { super(new String[] {"v","vanish","riding","ride"}, "Vanish mount/unmount."); }
    @Override public String setSyntax() { return "v/vanish/riding/ride <mount/on/dismount/off>"; }
    @Override public void onCommand(String[] args) { this.print("Vanish command not ported to 1.21.11."); }
}
