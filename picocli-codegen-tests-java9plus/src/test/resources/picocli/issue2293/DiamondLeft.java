package picocli.issue2293;

import picocli.CommandLine;

@CommandLine.Command(name = "left", subcommands = DiamondShared.class)
class DiamondLeft { }
