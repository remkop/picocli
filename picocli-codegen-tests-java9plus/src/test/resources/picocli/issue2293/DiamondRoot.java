package picocli.issue2293;

import picocli.CommandLine;

@CommandLine.Command(name = "root", subcommands = { DiamondLeft.class, DiamondRight.class })
class DiamondRoot { }
