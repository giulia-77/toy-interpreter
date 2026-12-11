# Toy Interpreter

A toy interpreter written in Java, built to explore programming language design and implementation fundamentals, including lexical analysis, parsing, and expression/AST evaluation.

## Overview

This project focuses on turning source code text into executable behavior through standard interpreter stages:
- **Lexing / Tokenization:** Reading raw input into meaningful tokens and handling basic syntax/lexical errors.
- **Parsing:** Building a structured representation (such as an Abstract Syntax Tree) from tokens.
- **Evaluation:** Traversing and evaluating expressions/statements according to language rules.

## Tech Stack

- **Language:** Java
- **Build / Tooling:** *(Add Maven, Gradle, or plain `javac` / IntelliJ / VS Code here)*

## Getting Started

### Prerequisites
- Java Development Kit (JDK) installed (e.g., JDK 17+)

### Build and Run
Update the commands below to match your project structure:

```bash
# Example using standard javac (adjust paths if using src/ or a package)
javac -d out $(find src -name "*.java")
java -cp out Main
