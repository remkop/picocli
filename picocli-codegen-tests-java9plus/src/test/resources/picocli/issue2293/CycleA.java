package picocli.issue2293;

import picocli.CommandLine;

@CommandLine.Command(name = "a", subcommands = CycleB.class)
class CycleA { }
