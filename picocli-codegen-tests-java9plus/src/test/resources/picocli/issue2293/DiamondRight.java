package picocli.issue2293;

import picocli.CommandLine;

@CommandLine.Command(name = "right", subcommands = DiamondShared.class)
class DiamondRight { }
