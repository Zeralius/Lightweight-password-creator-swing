# Lightweight Password Creator (Swing)

A simple, no-fuss desktop password generator built with Java Swing.
No external dependencies, no telemetry, no web connection needed.
Just a clean UI that runs offline and generates strong passwords on
the spot.

## Screenshot

![Screenshot](screenshot1.png)

## Features

- Password length control via slider (6 to 32 characters)
- Toggle character sets: uppercase, lowercase, digits, special characters
- Guarantees at least one character from every selected set
- Copy generated password to clipboard with one click
- "Copied!" confirmation feedback
- Built with SecureRandom for cryptographic strength

## Requirements

- Java 21 or later
- Maven 3.8+ (to build)

## Build and Run

```bash
mvn clean package
java -jar target/Lightweight-password-creator-swing-1.0-SNAPSHOT.jar
```

## Usage

1. Move the slider to set your desired password length.
2. Check or uncheck the character sets you want to include.
3. Click "Generate Password" to create a new password.
4. Click "Copy to Clipboard" to copy it for use.

## License

MIT
