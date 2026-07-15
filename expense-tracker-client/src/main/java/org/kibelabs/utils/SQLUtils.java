package org.kibelabs.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.kibelabs.models.Transaction;
import org.kibelabs.models.TransactionCategory;
import org.kibelabs.models.User;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class SQLUtils {
    public static User getUserByEmail(String userEmail) {
        // authenticate email and password
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/users?email=" + userEmail,
                    APIUtils.RequestMethod.GET, null);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(getUserByEmail): " + conn.getResponseCode());
                return null;
            }

            String userDataJson = APIUtils.readApiResponse(conn);

            JsonObject jsonObject = JsonParser.parseString(userDataJson).getAsJsonObject();

            // extract the json data
            int id = jsonObject.get("id").getAsInt();
            String name = jsonObject.get("name").getAsString();
            String email = jsonObject.get("email").getAsString();
            String password = jsonObject.get("password").getAsString();
            LocalDateTime createdAt = new Gson().fromJson(jsonObject.get("created_at"), LocalDateTime.class);

            return new User(id, name, email, password, createdAt);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null)
                conn.disconnect();
        }

        return null;
    }

    // post
    public static boolean postLoginUser(String email, String password) {
        // authenticate email and password
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/users/login?email=" + email + "&password=" + password,
                    APIUtils.RequestMethod.POST, null);

            if (conn.getResponseCode() != 200) {
                return false;
            }

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null)
                conn.disconnect();
        }

        return true;
    }

    public static ApiResponse postCreateUser(JsonObject userData) {
        HttpURLConnection conn = null;

        try {
            conn = APIUtils.fetchApi(
                    "/users/register",
                    APIUtils.RequestMethod.POST,
                    userData);

            int statusCode = conn.getResponseCode();

            InputStream inputStream;

            if (statusCode >= HttpURLConnection.HTTP_BAD_REQUEST) {
                inputStream = conn.getErrorStream();
            } else {
                inputStream = conn.getInputStream();
            }

            StringBuilder response = new StringBuilder();

            if (inputStream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }
            }

            String message = "";

            if (!response.isEmpty()) {
                JsonObject jsonResponse = JsonParser
                        .parseString(response.toString())
                        .getAsJsonObject();

                if (jsonResponse.has("message")) {
                    message = jsonResponse.get("message").getAsString();
                }
            }

            return new ApiResponse(statusCode, message);

        } catch (IOException e) {
            e.printStackTrace();
            return new ApiResponse(
                    HttpURLConnection.HTTP_INTERNAL_ERROR,
                    "Unable to connect to the server.");
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static List<TransactionCategory> getAllTransactionCategoriesByUser(User user) {
        List<TransactionCategory> categories = new ArrayList<>();
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction-category/user/" + user.getId(),
                    APIUtils.RequestMethod.GET, null);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(getAllTransactionCategoriesByUser): " + conn.getResponseCode());
            }

            String result = APIUtils.readApiResponse(conn);
            JsonArray resultJsonArray = new JsonParser().parse(result).getAsJsonArray();

            for (JsonElement jsonElement : resultJsonArray) {
                int categoryId = jsonElement.getAsJsonObject().get("id").getAsInt();
                String categoryName = jsonElement.getAsJsonObject().get("categoryName").getAsString();
                String categoryColor = jsonElement.getAsJsonObject().get("categoryColor").getAsString();

                categories.add(new TransactionCategory(categoryId, categoryName, categoryColor));
            }

            return categories;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null)
                conn.disconnect();
        }

        return null;
    }

    public static List<Transaction> getRecentTransactionByUserId(int userId, int startPage, int endPage, int size) {
        List<Transaction> recentTransactions = new ArrayList<>();

        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction/recent/user/" + userId +
                            "?startPage=" + startPage + "&endPage=" + endPage + "&size=" + size,
                    APIUtils.RequestMethod.GET,
                    null);

            if (conn.getResponseCode() != 200) {
                return null;
            }

            String results = APIUtils.readApiResponse(conn);
            JsonArray resultJsonArray = new JsonParser().parse(results).getAsJsonArray();
            for (int i = 0; i < resultJsonArray.size(); i++) {
                JsonObject transactionJsonObj = resultJsonArray.get(i).getAsJsonObject();
                int transactionId = transactionJsonObj.get("id").getAsInt();

                TransactionCategory transactionCategory = null;
                if (transactionJsonObj.has("transactionCategory")
                        && !transactionJsonObj.get("transactionCategory").isJsonNull()) {
                    JsonObject transactionCategoryJsonObj = transactionJsonObj.get("transactionCategory")
                            .getAsJsonObject();
                    int transactionCategoryId = transactionCategoryJsonObj.get("id").getAsInt();
                    String transactionCategoryName = transactionCategoryJsonObj.get("categoryName").getAsString();
                    String transactionCategoryColor = transactionCategoryJsonObj.get("categoryColor").getAsString();

                    transactionCategory = new TransactionCategory(
                            transactionCategoryId,
                            transactionCategoryName,
                            transactionCategoryColor);
                }

                String transactionName = transactionJsonObj.get("transactionName").getAsString();
                double transactionAmount = transactionJsonObj.get("transactionAmount").getAsDouble();
                LocalDate transactionDate = LocalDate.parse(transactionJsonObj.get("transactionDate").getAsString());
                String transactionType = transactionJsonObj.get("transactionType").getAsString();

                Transaction transaction = new Transaction(
                        transactionId,
                        transactionCategory,
                        transactionName,
                        transactionAmount,
                        transactionDate,
                        transactionType);

                recentTransactions.add(transaction);
            }

            return recentTransactions;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return null;
    }

    public static List<Transaction> getAllTransactionsByUserId(int userId, int year, Integer month) {
        List<Transaction> transactions = new ArrayList<>();

        HttpURLConnection conn = null;
        String apiPath = "/transaction/user/" + userId + "?year=" + year;
        if (month != null)
            apiPath += "&month=" + month;

        try {
            conn = APIUtils.fetchApi(
                    apiPath,
                    APIUtils.RequestMethod.GET,
                    null);

            if (conn.getResponseCode() != 200) {
                return null;
            }

            String results = APIUtils.readApiResponse(conn);
            JsonArray resultJson = new JsonParser().parse(results).getAsJsonArray();

            for (int i = 0; i < resultJson.size(); i++) {
                JsonObject transactionJsonObj = resultJson.get(i).getAsJsonObject();
                int transactionId = transactionJsonObj.get("id").getAsInt();

                TransactionCategory transactionCategory = null;
                if (transactionJsonObj.has("transactionCategory")
                        && !transactionJsonObj.get("transactionCategory").isJsonNull()) {
                    JsonObject transactionCategoryJsonObj = transactionJsonObj.get("transactionCategory")
                            .getAsJsonObject();
                    int transactionCategoryId = transactionCategoryJsonObj.get("id").getAsInt();
                    String transactionCategoryName = transactionCategoryJsonObj.get("categoryName").getAsString();
                    String transactionCategoryColor = transactionCategoryJsonObj.get("categoryColor").getAsString();

                    transactionCategory = new TransactionCategory(
                            transactionCategoryId,
                            transactionCategoryName,
                            transactionCategoryColor);
                }

                String transactionName = transactionJsonObj.get("transactionName").getAsString();
                double transactionAmount = transactionJsonObj.get("transactionAmount").getAsDouble();
                LocalDate transactionDate = LocalDate.parse(transactionJsonObj.get("transactionDate").getAsString());
                String transactionType = transactionJsonObj.get("transactionType").getAsString();

                Transaction transaction = new Transaction(
                        transactionId,
                        transactionCategory,
                        transactionName,
                        transactionAmount,
                        transactionDate,
                        transactionType);

                transactions.add(transaction);
            }

            return transactions;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return null;
    }

    public static List<Integer> getAllDistinctYears(int userId) {
        List<Integer> distinctYears = new ArrayList<>();
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction/years/" + userId,
                    APIUtils.RequestMethod.GET, null);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(getAllDistinctYears): " + conn.getResponseCode());
            }

            String result = APIUtils.readApiResponse(conn);
            JsonArray resultsArray = new JsonParser().parse(result).getAsJsonArray();

            for (int i = 0; i < resultsArray.size(); i++) {
                int year = resultsArray.get(i).getAsInt();
                distinctYears.add(year);
            }

            return distinctYears;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null)
                conn.disconnect();
        }

        return null;
    }

    public static boolean postTransactionCategory(JsonObject transactionCategoryData) {
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction-category",
                    APIUtils.RequestMethod.POST,
                    transactionCategoryData);

            if (conn.getResponseCode() != 200) {
                return false;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return false;
    }

    public static boolean postTransaction(JsonObject transactionData) {
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction/create",
                    APIUtils.RequestMethod.POST,
                    transactionData);

            if (conn.getResponseCode() != 200) {
                return false;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return false;
    }

    // update
    public static boolean putTransaction(JsonObject newTransactionData) {
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction",
                    APIUtils.RequestMethod.PUT,
                    newTransactionData);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(putTransaction): " + conn.getResponseCode());
                return false;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return false;
    }

    public static boolean putTransactionCategory(int categoryId, String newCategoryName, String newCategoryColor) {
        HttpURLConnection conn = null;

        String encodedCategoryName = URLEncoder.encode(newCategoryName, StandardCharsets.UTF_8);
        String encodedCategoryColor = URLEncoder.encode(newCategoryColor, StandardCharsets.UTF_8);

        try {
            conn = APIUtils.fetchApi(
                    "/transaction-category/" + categoryId + "?newCategoryName=" + encodedCategoryName +
                            "&newCategoryColor=" + encodedCategoryColor,
                    APIUtils.RequestMethod.PUT,
                    null);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(putTransactionCategory): " + conn.getResponseCode());
                return false;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return false;
    }

    // delete
    public static boolean deleteTransactionCategoryById(int categoryId) {
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction-category/" + categoryId,
                    APIUtils.RequestMethod.DELETE,
                    null);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(deleteTransactionCategoryById): " + conn.getResponseCode());
                return false;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return false;
    }

    public static boolean deleteTransactionById(int transactionId) {
        HttpURLConnection conn = null;
        try {
            conn = APIUtils.fetchApi(
                    "/transaction/" + transactionId,
                    APIUtils.RequestMethod.DELETE,
                    null);

            if (conn.getResponseCode() != 200) {
                System.out.println("Error(deleteTransactionById): " + conn.getResponseCode());
                return false;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return false;
    }
}
