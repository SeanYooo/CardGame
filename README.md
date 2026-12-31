# CardGame

A two-player card battle game in Java. You can play it in the terminal or in a Swing window, and both use the same rules code.

<p>
  <img src="CardGame-Sean/assets/cards/aquira.png" width="130" alt="Aquira card">
  <img src="CardGame-Sean/assets/cards/takiru.png" width="130" alt="Takiru card">
  <img src="CardGame-Sean/assets/cards/levi.png" width="130" alt="Levi card">
  <img src="CardGame-Sean/assets/cards/sean.png" width="130" alt="Sean card">
  <img src="CardGame-Sean/assets/cards/linus_torvalds.png" width="130" alt="Linus Torvalds card">
</p>

I wrote the code without AI, and I designed the cards in Photoshop. The names on the regular cards are also written in Baybayin, a precolonial Filipino script.

## Play it

You need a JDK. The game looks for its images and decks in the folder you run it from, so go into `CardGame-Sean` first.

```bash
cd CardGame-Sean
javac *.java
```

In a window:

```bash
java GameApp
```

In the terminal, with the two players' names:

```bash
java GameConsole Ana Ben
```

## Rules

- Each player holds five cards, and the first one is active.
- On your turn, attack with your active card or swap it for your strongest one on the bench.
- Knock out a card to earn a token. The other player draws a new card if the deck has any left.
- The first to three tokens wins.

| Type | Double damage to | Half damage to |
|---|---|---|
| Dragon | Ghost, Human | Fairy, God |
| Ghost | Fairy, Human | Dragon, God |
| Fairy | Dragon, Human | Ghost, God |
| Human | Dragon, Ghost, Fairy | God |
| God | Everything except God | God |

## Decks

The 26 regular cards came with names and numbers already set. I added a Human card (me) and five God cards, including Linus Torvalds and Alan Turing. Some of them talk.

To use them, load the deck from a file when the game asks. God cards only show up with random deal on, and even then they're rare.

To make your own deck, put a `newCards.txt` in `CardGame-Sean`, with one card per line and at least 10 cards:

```
Dragon Aquira 174 26
```

That's type, name, health, and attack. Names can't have spaces.

## Rough edges

- In the terminal, a typo instead of `attack` or `swap` uses up your turn.
- A deck with fewer than 10 cards never finishes dealing.
