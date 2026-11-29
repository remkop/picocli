package picocli.issue2293;

import picocli.CommandLine;

@CommandLine.Command(name = "b", subcommands = CycleA.class)
class CycleB { }
