package picocli.annotation.processing.tests;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;
import org.junit.Test;

import javax.annotation.processing.Processor;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static com.google.testing.compile.Compiler.javac;

public class Issue2293Test {
    @Test
    public void testCyclicSubcommandHierarchyReportsCompileError() {
        Processor processor = new AnnotatedCommandSourceGeneratorProcessor();
        Compilation compilation =
                javac()
                        .withProcessors(processor)
                        .compile(JavaFileObjects.forResource("picocli/issue2293/CycleA.java"),
                                JavaFileObjects.forResource("picocli/issue2293/CycleB.java"));

        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("cyclic subcommand hierarchy: picocli.issue2293.CycleA -> picocli.issue2293.CycleB -> picocli.issue2293.CycleA");
    }

    @Test
    public void testDirectSelfReferenceReportsCompileError() {
        // the exact case from the issue: a command that is a direct subcommand of itself
        Processor processor = new AnnotatedCommandSourceGeneratorProcessor();
        Compilation compilation =
                javac()
                        .withProcessors(processor)
                        .compile(JavaFileObjects.forResource("picocli/issue2293/SelfRef.java"));

        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("cyclic subcommand hierarchy: picocli.issue2293.SelfRef -> picocli.issue2293.SelfRef");
    }

    @Test
    public void testNestedClassCycleReportsCompileError() {
        // nested classes use dotted qualified names in both TypeMirror strings and TypeElement
        // qualified names; the cycle key contract must hold for them too
        Processor processor = new AnnotatedCommandSourceGeneratorProcessor();
        Compilation compilation =
                javac()
                        .withProcessors(processor)
                        .compile(JavaFileObjects.forResource("picocli/issue2293/NestedOuter.java"));

        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("cyclic subcommand hierarchy");
        assertThat(compilation).hadErrorContaining("picocli.issue2293.NestedOuter.NestedA");
        assertThat(compilation).hadErrorContaining("picocli.issue2293.NestedOuter.NestedB");
    }

    @Test
    public void testDiamondSubcommandReuseCompiles() {
        Processor processor = new AnnotatedCommandSourceGeneratorProcessor();
        Compilation compilation =
                javac()
                        .withProcessors(processor)
                        .compile(JavaFileObjects.forResource("picocli/issue2293/DiamondRoot.java"),
                                JavaFileObjects.forResource("picocli/issue2293/DiamondLeft.java"),
                                JavaFileObjects.forResource("picocli/issue2293/DiamondRight.java"),
                                JavaFileObjects.forResource("picocli/issue2293/DiamondShared.java"));

        assertThat(compilation).succeeded();
    }
}
