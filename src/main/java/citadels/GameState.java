package citadels;

import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for saving and loading game states.
 */
public class GameState {
    private int crownOwner;
    private int currentRound;
    private boolean gameEnded;
    private List<PlayerState> players;
    private List<DistrictCard> districtDeck;
    private List<CharacterCard> characterDeck;

    private static final ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public GameState() {
        this.players = new ArrayList<>();
        this.districtDeck = new ArrayList<>();
        this.characterDeck = new ArrayList<>();
    }

    public int getCrownOwner() {
        return crownOwner;
    }

    public void setCrownOwner(int crownOwner) {
        this.crownOwner = crownOwner;
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(int currentRound) {
        this.currentRound = currentRound;
    }

    public boolean isGameEnded() {
        return gameEnded;
    }

    public void setGameEnded(boolean gameEnded) {
        this.gameEnded = gameEnded;
    }

    public List<PlayerState> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerState> players) {
        this.players = players;
    }

    public List<DistrictCard> getDistrictDeck() {
        return districtDeck;
    }

    public void setDistrictDeck(List<DistrictCard> districtDeck) {
        this.districtDeck = districtDeck;
    }

    public List<CharacterCard> getCharacterDeck() {
        return characterDeck;
    }

    public void setCharacterDeck(List<CharacterCard> characterDeck) {
        this.characterDeck = characterDeck;
    }

    /**
     * Creates a GameState object from a JSON string.
     * @param json JSON string representing a game state
     * @return GameState object
     */
    public static GameState fromJson(String json) {
        try {
            return objectMapper.readValue(json, GameState.class);
        } catch (IOException e) {
            throw new RuntimeException("Error deserializing JSON to GameState", e);
        }
    }

    /**
     * Inner class representing the state of a player.
     */
    public static class PlayerState {
        private int id;
        private String name;
        private int gold;
        private List<DistrictCard> hand;
        private List<DistrictCard> city;
        private CharacterCard character;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getGold() {
            return gold;
        }

        public void setGold(int gold) {
            this.gold = gold;
        }

        public List<DistrictCard> getHand() {
            return hand;
        }

        public void setHand(List<DistrictCard> hand) {
            this.hand = hand;
        }

        public List<DistrictCard> getCity() {
            return city;
        }

        public void setCity(List<DistrictCard> city) {
            this.city = city;
        }

        public CharacterCard getCharacter() {
            return character;
        }

        public void setCharacter(CharacterCard character) {
            this.character = character;
        }
    }
} 