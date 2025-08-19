package com.learning.web;

import static spark.Spark.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonParseException;
import com.learning.services.LibraryService;
import com.learning.services.UserService;
import com.learning.models.Book;
import com.learning.models.User;

import java.util.List;

/**
 * API REST minimale per la Library usando SparkJava.
 * Espone endpoint GET/POST per i libri e serve file statici da /web
 */
public class ApiServer {
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(java.time.LocalDate.class, (JsonSerializer<java.time.LocalDate>) (src, typeOfSrc, context) ->
                    new com.google.gson.JsonPrimitive(src.toString()))
            .registerTypeAdapter(java.time.LocalDate.class, (JsonDeserializer<java.time.LocalDate>) (json, type, ctx) -> {
                try {
                    return java.time.LocalDate.parse(json.getAsString());
                } catch (Exception e) {
                    throw new JsonParseException(e);
                }
            })
            .registerTypeAdapter(java.time.LocalDateTime.class, (JsonSerializer<java.time.LocalDateTime>) (src, typeOfSrc, context) ->
                    new com.google.gson.JsonPrimitive(src.toString()))
            .registerTypeAdapter(java.time.LocalDateTime.class, (JsonDeserializer<java.time.LocalDateTime>) (json, type, ctx) -> {
                try {
                    return java.time.LocalDateTime.parse(json.getAsString());
                } catch (Exception e) {
                    throw new JsonParseException(e);
                }
            })
            .create();

    public static void main(String[] args) {
        port(4567);

        // Serve static files dalla cartella src/web
        staticFiles.externalLocation("src/web");

    LibraryService libraryService = new LibraryService();
    UserService userService = new UserService();

        path("/api", () -> {
            get("/books", (req, res) -> {
                res.type("application/json");
                List<Book> books = libraryService.cercaLibri(null);
                return gson.toJson(books);
            });

            // Users endpoints
            get("/users", (req, res) -> {
                res.type("application/json");
                return gson.toJson(userService.cercaUtenti(null));
            });

            post("/users", (req, res) -> {
                res.type("application/json");
                try {
                    User user = gson.fromJson(req.body(), User.class);
                    userService.aggiungiUtente(user);
                    res.status(201);
                    return gson.toJson(user);
                } catch (Exception e) {
                    res.status(400);
                    return gson.toJson(java.util.Map.of("error", e.getMessage()));
                }
            });

            // Borrow a book
            post("/borrow", (req, res) -> {
                res.type("application/json");
                try {
                    java.util.Map<String, Object> body = gson.fromJson(req.body(), java.util.Map.class);
                    String email = (String) body.get("email");
                    String isbn = (String) body.get("isbn");
                    if (email == null || isbn == null) {
                        res.status(400);
                        return gson.toJson(java.util.Map.of("error", "email and isbn required"));
                    }

                    Book book = libraryService.trovaLibroPerIsbn(isbn);
                    if (book == null) {
                        res.status(404);
                        return gson.toJson(java.util.Map.of("error", "book not found"));
                    }

                    userService.gestisciPrestito(email, book);
                    res.status(200);
                    return gson.toJson(java.util.Map.of("status", "borrowed", "isbn", isbn, "email", email));
                } catch (Exception e) {
                    res.status(400);
                    return gson.toJson(java.util.Map.of("error", e.getMessage()));
                }
            });

            // Return a book
            post("/return", (req, res) -> {
                res.type("application/json");
                try {
                    java.util.Map<String, Object> body = gson.fromJson(req.body(), java.util.Map.class);
                    String email = (String) body.get("email");
                    String isbn = (String) body.get("isbn");
                    if (email == null || isbn == null) {
                        res.status(400);
                        return gson.toJson(java.util.Map.of("error", "email and isbn required"));
                    }

                    Book book = libraryService.trovaLibroPerIsbn(isbn);
                    if (book == null) {
                        res.status(404);
                        return gson.toJson(java.util.Map.of("error", "book not found"));
                    }

                    userService.gestisciRestituzione(email, book);
                    res.status(200);
                    return gson.toJson(java.util.Map.of("status", "returned", "isbn", isbn, "email", email));
                } catch (Exception e) {
                    res.status(400);
                    return gson.toJson(java.util.Map.of("error", e.getMessage()));
                }
            });

            // Get loans for a user
            get("/users/:email/loans", (req, res) -> {
                res.type("application/json");
                String email = req.params("email");
                User u = userService.trovaUtentePerEmail(email);
                if (u == null) {
                    res.status(404);
                    return gson.toJson(java.util.Map.of("error", "user not found"));
                }
                return gson.toJson(u.getLibriInPrestito());
            });

            post("/books", (req, res) -> {
                res.type("application/json");
                try {
                    Book book = gson.fromJson(req.body(), Book.class);
                    libraryService.aggiungiLibro(book);
                    res.status(201);
                    return gson.toJson(book);
                } catch (Exception e) {
                    res.status(400);
                    return gson.toJson(java.util.Map.of("error", e.getMessage()));
                }
            });
        });

        // Root redirect
        get("/", (req, res) -> {
            res.redirect("/index.html");
            return null;
        });
    }
}
