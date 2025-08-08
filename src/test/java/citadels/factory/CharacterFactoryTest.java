package citadels.factory;

import citadels.cards.CharacterCard;
import citadels.character.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the CharacterFactory class
 */
public class CharacterFactoryTest {

    /**
     * Test that createCharacter returns null when given a null card
     */
    @Test
    public void testCreateCharacterWithNullCard() {
        citadels.character.Character character = CharacterFactory.createCharacter(null);
        assertNull(character, "Should return null when card is null");
    }

    /**
     * Test that createCharacter returns null for an unknown character name
     */
    @Test
    public void testCreateCharacterWithUnknownName() {
        CharacterCard unknownCard = new CharacterCard("Unknown", 1);
        citadels.character.Character character = CharacterFactory.createCharacter(unknownCard);
        assertNull(character, "Should return null for unknown character name");
    }

    /**
     * Test character creation for Assassin
     */
    @Test
    public void testCreateAssassin() {
        CharacterCard card = new CharacterCard("Assassin", 1);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Assassin");
        assertTrue(character instanceof Assassin, "Should create an Assassin character");
        assertEquals("assassin", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for Thief
     */
    @Test
    public void testCreateThief() {
        CharacterCard card = new CharacterCard("Thief", 2);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Thief");
        assertTrue(character instanceof Thief, "Should create a Thief character");
        assertEquals("thief", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for Magician
     */
    @Test
    public void testCreateMagician() {
        CharacterCard card = new CharacterCard("Magician", 3);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Magician");
        assertTrue(character instanceof Magician, "Should create a Magician character");
        assertEquals("magician", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for King
     */
    @Test
    public void testCreateKing() {
        CharacterCard card = new CharacterCard("King", 4);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for King");
        assertTrue(character instanceof King, "Should create a King character");
        assertEquals("king", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for Bishop
     */
    @Test
    public void testCreateBishop() {
        CharacterCard card = new CharacterCard("Bishop", 5);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Bishop");
        assertTrue(character instanceof Bishop, "Should create a Bishop character");
        assertEquals("bishop", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for Merchant
     */
    @Test
    public void testCreateMerchant() {
        CharacterCard card = new CharacterCard("Merchant", 6);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Merchant");
        assertTrue(character instanceof Merchant, "Should create a Merchant character");
        assertEquals("merchant", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for Architect
     */
    @Test
    public void testCreateArchitect() {
        CharacterCard card = new CharacterCard("Architect", 7);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Architect");
        assertTrue(character instanceof Architect, "Should create an Architect character");
        assertEquals("architect", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation for Warlord
     */
    @Test
    public void testCreateWarlord() {
        CharacterCard card = new CharacterCard("Warlord", 8);
        citadels.character.Character character = CharacterFactory.createCharacter(card);
        assertNotNull(character, "Should create character for Warlord");
        assertTrue(character instanceof Warlord, "Should create a Warlord character");
        assertEquals("warlord", character.getName().toLowerCase(), "Character name should match");
    }

    /**
     * Test character creation with mixed case names
     */
    @Test
    public void testCreateCharacterCaseInsensitive() {
        CharacterCard mixedCaseCard = new CharacterCard("kInG", 4);
        citadels.character.Character character = CharacterFactory.createCharacter(mixedCaseCard);
        assertNotNull(character, "Should create character despite mixed case");
        assertTrue(character instanceof King, "Should create a King character");
    }
} 