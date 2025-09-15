[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/v5UbKVln)
# Polymorphia Homework Sequence

This sequence of homework assignments is designed to
give you practice in OO design and implementation using
the four pillars of OO:

* Abstraction
* Polymorphism
* Inheritance
* Encapsulation

Along with the SOLID principles:

* Single Responsibility Principle
* Open for Extension; Closed for Modifications
* Liskov Substitution Principle (IS-A relationship)
* Interface Fidelity Principle
* Dependency Injection

Plus:

* DRY (Don't Repeat Yourself)
* KISS (Keep It Simple, Stupid)
* YAGNI (You Ain't Gonna Need It)

## Deductions

Here I list all the ways you can lose points on any programming assignment in this class, going forward.
You will lose 1 point for each of the following, up to a maximum of 10 points. Use this as a checklist before
submitting your code.

- [ ] Magic numbers or strings
- [ ] Poorly named variables, methods, classes, interfaces, etc.
- [ ] Poorly formatted code
- [ ] Breaking encapsulation (you might need to delete or modify a method to fix this. Pay special attention to
  the access modifiers of your methods and variables)
- [ ] Missing or incomplete README.md file (including missing names, Java version, test coverage screenshot, etc.)
- [ ] Missing or incomplete game output files (2 runs of the game)
- [ ] Each method that isn't covered by a test

---

- [ ] Each method that is larger than 20 lines, if it tries to do more than one thing
- [ ] Each use of System.out.println in your main code – replace it with logging statements.
- [ ] Include citations (URLs or AI agent) of any code from external sources.

# CSCI 4448/5448 - Homework 3: Dependency Injection and Logging

**Value: 39 Points**

## Dependency Injection and Reducing Coupling

Whenever we use the _new_ operator in Java, we are tightly coupling our code to a specific implementation.
In this assignment need to eliminate all uses of the _new_ operator in your src/main/java classes. It is okay (actually
necessary) to use _new_ in your test classes.

There are two exceptions to this rule:

* You can use _new_ in the Die class, which creates an instance of Random.
* You can use _new_ to create collections like ArrayList, HashMap, etc.

You will need to use Dependency Injection (DI) to accomplish this. You can use either Constructor Injection (passing
arguments into the constructor for a class) or Setter Injection (creating objects outside the class and then setting
them on another object). Do NOT use a DI framework like Spring or Google Guice for this assignment.

Each time you break encapsulation, we deduct 1% off your grade, up to a maximum of 5% off. How do you know you are
breaking encapsulation? One way is to investigate wherever you have a string of dotted method calls, like this:

    myIvar.getMyAtributes().get(2).getType() == “Creature”

Instead, just delegate the work to the top level object:

    myIvar.isCreature()

A string of cascading messages doesn’t always break encapsulation, but it should signal you to take another
look at the code. It’s what’s known as a “code smell.” In some cases the object returned from each dotted
message is the same object (as in the Builder pattern we’ll see later in this course). In that case,
encapsulation is not broken.

Another significant benefit of replacing a string of dotted method calls is the opportunity to name the
action being performed and thereby write self-documenting code.

Another tip for figuring out if you are breaking encapsulation is that your code operates on internal data of a
different object, even if accessed via a getter. Whenever you spot this, ask yourself, “Could this operation be
moved inside that other object?” A simple example of this, that is relevant to Polymorphia, is the following:

    if (myCreature.getHealth() <= 0) {
        // do something
    }

This code is breaking encapsulation because it is operating on the internal data of the Creature object.
Instead, delegate the work to the Creature object:

    if (myCreature.isDead()) {
        // do something
    }

Use Inheritance to make your code DRY (Don’t Repeat Yourself), modular, and easy to understand. In this homework,
the only inheritance hierarchy will probably include the Adventurer and the Creature classes. Try to keep your methods
short (less than ten lines). Shorter methods are easier to understand and easier to reuse.

## Logging

In this assignment we are going to eliminate all println statements from our mainline (src/main) code. We still want to
monitor
the state of the game however, so we're going to replace println statements with logging statements. Logging gives us
a level of indirection so that, without modifying our code, we could change the destination of our logging statements,
say, from the console to a file. Or even turn them off completely if our program is run in a server and no one ever
looks at the console.

    In general (there are always exceptions), we never want to have print statements in our mainline code.

You need to log the following events:

* State of the game after every turn
* Death of an Adventurer, logging the name of the Adventurer that died
* Death of a Creature, logging the name of the Creature that died
* End of the game, logging who won

We’re going to use the _logback_ logging library. It is already set up in the build.gradle file. You can find
documentation for logback here: https://logback.qos.ch/manual/index.html. I've included a logback.xml file in the
resources directory that configures logging to the console. You can modify this file if you want to change the logging
format or the logging level. The default logging level is DEBUG, which means that all logging statements.

An example of how to use logback is included in the Polymorphia class. At the top of
each class that uses logging, you'll see a line like this:

```java
private static final Logger logger = LoggerFactory.getLogger(Polymorphia.class);
```

This line creates a logger for the class.
A common mistake here is to use the wrong Logger class. You should use the Logger class from the
logback library (org.slf4j.Logger), not the Logger class from the java.util.logging library. Make
sure you have this import statement at the top of the class:

```java
import org.slf4j.Logger;
```

Another common mistake is to use the wrong logger name. The logger name should be the fully qualified name of the
class. This happens mostly when you copy and paste the code from one class to another.

Now that we have defined a logger, we can use it like this:

```java
logger.info("The game ended after {} turns.",turnCount);
```

where the method _info_ is used to log an informational message. There are other logging levels, including
_debug_, _warn_, and _error_.

---

Do not change the spirit of any of the existing tests. You can add code to create objects and inject them into other
objects, but do not change the existing tests in any other way. You can add new tests if you want.

Put all team members' names here:

    Names: <Team Members here>
    Java Version: 23
    Test Coverage Screenshot pasted below:

For all code submissions, the following will be required:

* The project builds with Gradle and runs successfully
* Adding any assumptions about your implementation in this README.md file. If anything
  isn't specified to your satisfaction in the homework description, that means you
  are free to decide for yourself. Just make sure to document your assumptions here.

This is a group assignment, as will be all the remaining homework assignments.
You will submit a URL to your GitHub Classroom repository.

In this homework you'll expand the type of maze/cave within which the game is played.
In **addition** to the 4-room maze from the previous homework:

```
[Room 1]----[Room 2]
    |           |    
    |           |    
[Room 3]----[Room 4]
```

You'll add the ability to play in a cave with a 3x3 layout of rooms like this:

```
[Room NW]----[Room N]----[Room NE]
   |             |           |    
   |             |           |    
[Room W] ----[Room C]----[Room E]
   |             |           |    
   |             |           |    
[Room SW]----[Room S]----[Room SE]

```

    Make sure to include tests against both maze layouts.

It is possible to write a method that will create a grid of rooms of any size, given the dimensions. This might be
handy, but that is not required for this assignment.

Also, extend the game to handle a list of Characters to be randomly placed in a room in the maze. In at least one
of your two games, make sure it starts with
with at least two Adventurers and five Creatures.

    Game play changes:
    * Adventures should start with a health of 5.0 and Creatures with a health of 3.0.
    * Only adventures execute a turn. Meaning creatures do not move rooms or initiate fights.

Play proceeds like this:

1. If a live Adventurer and a live Creature are in the same room, they fight. The difference in their die rolls is
   subtracted from the health of the loser. If they roll the same number, nothing happens and the turn ends.
2. An Adventure/Creature is alive if their health is greater than 0.
3. Regardless of the outcome of the fight, both the Adventurer and the Creature lose half a point (0.5) of health.
4. The Adventurer still moves to a random neighboring room if no Creature is in the room and it still costs a
   quarter point (0.25) of health to move rooms.
5. That is it for each turn.
6. The game ends when either all the Adventurers or all the Creatures die.

A “fight” occurs like this:

    The Adventurer and the Creature both roll a 6-sided die.
    If they roll the same number, nothing happens and the turn ends.
    If one value is greater than the other, the difference is subtracted from the health of the loser. 
    That ends the turn.

The game proceeds through multiple turns until either all the Adventurers or all the Creatures are dead.

# Submission and Grading

The submission will be a URL to the GitHub repository. The repository should contain well-structured OO Java
code for the Polymorphia simulation, the two captured text files with the program results requested,
and a README file that has the names of the team members, the Java version,
and any other comments on the work – including documenting any assumptions or interpretations of the problem.
Only one URL submission is required per team.

## Rubric

- 10 points for readable, OO-style code:
    - Write self-documenting code with meaningful names for everything: variables, methods, classes, interfaces, etc.
    - Use inheritance to DRY up your code.
    - Use encapsulation to hide implementation details -- use private/protected/public appropriately.
    - classes should be cohesive and have a single responsibility.
- 15 points for correct use of dependency injection to eliminate all uses of the _new_ operator and coupling to concrete
  classes.
- 5 points for correct use of logging to eliminate all println statements.
- 5 points for correctly structured output: Submit the output generated from running your game. Indicate which test was
  run to produce this output.
- 1 point each for a comment in the code describing an example of:
    - Encapsulation / Information Hiding
    - Dependency Injection
    - Polymorphism
    - Inheritance

## Github Guidelines

All code submissions for this course will be managed through GitHub Classroom.
Since Homework 2 is a team assignment, only one repository submission is required per team. Hence, please do the
following:

* TEAM-MEMBER-1 generates the repository.
* TEAM-MEMBER-1 adds TEAM-MEMBER-2 as a collaborator with write permissions.

ONLY ONE of the team members submits the repository link in Canvas. You'll both get credit for the submission.

Please do not make the repositories public since this violates the Honor Code.
Please note that repositories not established using the GitHub Classroom link will not be considered valid for
submission.

Please contact the class staff if you encounter technical difficulties or have questions about the setup process.

## Overall Project Guidelines

Assignments will be accepted late for one day only with a penalty of 10%.
After that, assignments will be given a 0 and will not be graded.

Use office hours, e-mail, or Piazza to reach the class staff regarding homework/project questions or if you have issues
completing the assignment.


## DAVID BENSON

#### ADDITIONS TO README BY DAVID BENSON ####

Team Names:
David Benson

Java Version: 11.0.24

## Game Output Samples
- [Run 1](run-2x2.txt)  
- [Run 2 (Includes 2 Adventurers 5 Creatures)](run-3x3.txt)

I don't know how to make the text files "viewable" in the README. Because of this, I'll just also post their contents below:

## Content of run-2x2:

Output for test printFullRunOn2x2():

Polymorphia MAZE: turn 1
Northwest:
Northeast:
Southwest:
Adventurer Alice(health: 4.75) is here
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 2
Northwest:
Adventurer Alice(health: 4.5) is here
Northeast:
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 3
Northwest:
Northeast:
Southwest:
Adventurer Alice(health: 4.25) is here
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 4
Northwest:
Adventurer Alice(health: 4) is here
Northeast:
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 5
Northwest:
Northeast:
Adventurer Alice(health: 3.75) is here
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 6
Northwest:
Adventurer Alice(health: 3.5) is here
Northeast:
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 7
Northwest:
Northeast:
Adventurer Alice(health: 3.25) is here
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 8
Northwest:
Adventurer Alice(health: 3) is here
Northeast:
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 9
Northwest:
Northeast:
Adventurer Alice(health: 2.75) is here
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 10
Northwest:
Adventurer Alice(health: 2.5) is here
Northeast:
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 11
Northwest:
Northeast:
Southwest:
Adventurer Alice(health: 2.25) is here
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 12
Northwest:
Adventurer Alice(health: 2) is here
Northeast:
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 13
Northwest:
Northeast:
Adventurer Alice(health: 1.75) is here
Southwest:
Southeast:
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 14
Northwest:
Northeast:
Southwest:
Southeast:
Adventurer Alice(health: 1.5) is here
Creature Chomper(health: 5) is here

Polymorphia MAZE: turn 15
Northwest:
Northeast:
Southwest:
Southeast:
Adventurer Alice(health: 1) is here
Creature Chomper(health: 2.5) is here

Polymorphia MAZE: turn 16
Northwest:
Northeast:
Southwest:
Southeast:
Adventurer Alice(health: 0.5) is here
Creature Chomper(health: 2) is here

Polymorphia MAZE: turn 17
Northwest:
Northeast:
Southwest:
Southeast:
Adventurer Alice(health: 0) is here
Creature Chomper(health: 1.5) is here

=== GAME OVER (2x2) ===
Winner: Creatures


## Content of run-3x3 (2 Adventurers 5 Creatures)

Output for test Output3x3ManyCharsTest, which includes the two Adventurers and five Creatures:

Polymorphia MAZE: turn 1
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Adventurer Bryn(health: 2.5) is here
Creature Bat1(health: 2.5) is here
West:
Creature Gob1(health: 3) is here
Center:
Creature Gob2(health: 3) is here
East:
Southwest:
Adventurer Aria(health: 4.5) is here
Creature Gob3(health: 1.5) is here
South:
Southeast:

Polymorphia MAZE: turn 2
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Adventurer Bryn(health: 2) is here
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Creature Gob2(health: 3) is here
East:
Southwest:
Adventurer Aria(health: 3) is here
Creature Gob3(health: 1) is here
South:
Southeast:

Polymorphia MAZE: turn 3
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Creature Gob2(health: 3) is here
East:
Adventurer Bryn(health: 1.75) is here
Southwest:
Adventurer Aria(health: 2.5) is here
Creature Gob3(health: 0.5) is here
South:
Southeast:

Polymorphia MAZE: turn 4
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Creature Gob2(health: 3) is here
East:
Southwest:
Adventurer Aria(health: 2) is here
Creature Gob3(health: 0) is here
South:
Southeast:
Adventurer Bryn(health: 1.5) is here

Polymorphia MAZE: turn 5
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Creature Gob2(health: 3) is here
East:
Adventurer Bryn(health: 1.25) is here
Southwest:
Creature Gob3(health: 0) is here
South:
Adventurer Aria(health: 1.75) is here
Southeast:

Polymorphia MAZE: turn 6
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Adventurer Bryn(health: 1) is here
Creature Gob2(health: 3) is here
East:
Southwest:
Adventurer Aria(health: 1.5) is here
Creature Gob3(health: 0) is here
South:
Southeast:

Polymorphia MAZE: turn 7
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Adventurer Bryn(health: 0.5) is here
Creature Gob2(health: 2.5) is here
East:
Southwest:
Creature Gob3(health: 0) is here
South:
Adventurer Aria(health: 1.25) is here
Southeast:

Polymorphia MAZE: turn 8
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Adventurer Aria(health: 1) is here
Creature Gob2(health: 2) is here
East:
Southwest:
Creature Gob3(health: 0) is here
South:
Southeast:

Polymorphia MAZE: turn 9
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Adventurer Aria(health: 0.5) is here
Creature Gob2(health: 0) is here
East:
Southwest:
Creature Gob3(health: 0) is here
South:
Southeast:

Polymorphia MAZE: turn 10
Northwest:
Creature Bat2(health: 3) is here
North:
Adventurer Aria(health: 0.25) is here
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Creature Gob2(health: 0) is here
East:
Southwest:
Creature Gob3(health: 0) is here
South:
Southeast:

Polymorphia MAZE: turn 11
Northwest:
Creature Bat2(health: 3) is here
North:
Northeast:
Creature Bat1(health: 0) is here
West:
Creature Gob1(health: 3) is here
Center:
Adventurer Aria(health: 0) is here
Creature Gob2(health: 0) is here
East:
Southwest:
Creature Gob3(health: 0) is here
South:
Southeast:

=== GAME OVER (3x3, many) ===
Winner: Creatures


## Code coverage screenshot:


