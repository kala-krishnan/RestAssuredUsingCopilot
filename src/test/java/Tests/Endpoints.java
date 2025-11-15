package Tests;

public enum Endpoints {
    BOOKS("/books");

    private final String path;

    Endpoints(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}

