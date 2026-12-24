package rina.onepop.club.client.command;
import rina.onepop.club.api.command.Command;
public class CommandSocial extends Command {
    public CommandSocial() { super(new String[] {"friend","enemy"}, "Command to add or remove friends/enemies."); }
    @Override public String setSyntax() { return "friend/enemy <list/clear> | <add/new/put/set/forced> <name> | <rem/remove/del/delete/unset> <name>"; }
    @Override public void onCommand(String[] args) { this.print("Social command not fully ported to 1.21.11."); }
}
