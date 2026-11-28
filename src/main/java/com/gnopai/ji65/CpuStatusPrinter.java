package com.gnopai.ji65;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

public class CpuStatusPrinter {

    public void printStatus(Cpu cpu, Exception e) {
        System.out.println("Error encountered running program: " + e.getMessage());
        printStatus(cpu);
    }

    public void printStatus(Cpu cpu) {
        System.out.print(getCpuStatus(cpu));
    }

    public String getCpuStatus(Cpu cpu) {
        return Stream.of(
                getRegisters(cpu),
                getStackValues(cpu)
        )
                .flatMap(List::stream)
                .collect(joining("\n"));
    }

    private String title(String text) {
        return String.format("-- %s --", text);
    }

    private List<String> getRegisters(Cpu cpu) {
        return List.of(
                title("Registers"),
                String.format("A:  %X", cpu.getAccumulator()),
                String.format("X:  %X", cpu.getX()),
                String.format("Y:  %X", cpu.getY()),
                String.format("SP: %X", cpu.getStackPointer()),
                String.format("PC: %X", cpu.getProgramCounter()),
                String.format("PS: %X", cpu.getProcessorStatus()),
                "\n"
        );
    }

    private List<String> getStackValues(Cpu cpu) {
        List<String> lines = new ArrayList<>();
        lines.add(title("Stack"));
        int previousValue = 0;
        boolean inEmptySpace = false;
        for (int i = 255; i >= 0; i--) {
            int value = cpu.getMemoryValue(new Address(256 + i));
            if (value == 0 && previousValue == 0) {
                if (!inEmptySpace) {
                    inEmptySpace = true;
                    lines.add("...");
                }
            } else {
                lines.add(String.format("%X %X:", i, value));
            }
            previousValue = value;
        }
        return lines;
    }
}
