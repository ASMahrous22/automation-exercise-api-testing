package utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

/**
 * DataReader — Reads JSON test data files using Gson and returns typed objects.
 *
 * <p>All test data files live under {@code src/test/resources/testdata/}.
 * Pass just the filename (with extension) and the target class — DataReader
 * handles the path resolution, file reading, and deserialization.</p>
 *
 * <p><b>Single-object file:</b></p>
 * <pre>{@code
 * // testdata/createUser.json → { "name": "...", "email": "..." }
 * UserModel user = DataReader.read("createUser.json", UserModel.class);
 * }</pre>
 *
 * <p><b>Array file:</b></p>
 * <pre>{@code
 * // testdata/users.json → [ { "email": "..." }, { "email": "..." } ]
 * List<UserModel> users = DataReader.readList("users.json", UserModel.class);
 * }</pre>
 *
 * @author ASMahrous
 */
public class DataReader
{
    private static final String TEST_DATA_PATH =
            System.getProperty("user.dir") + "/src/test/resources/testdata/";

    private static final Gson GSON = new Gson();

    private DataReader() {}

    /**
     * Reads a JSON file and deserializes it into a single instance of {@code T}.
     *
     * @param fileName  the JSON filename, e.g. {@code "createUser.json"}
     * @param dataClass the class to deserialize into
     * @param <T>       the target type
     * @return a populated instance of {@code T}
     */
    public static <T> T read(String fileName, Class<T> dataClass)
    {
        String fullPath = TEST_DATA_PATH + fileName;
        try (FileReader reader = new FileReader(fullPath))
        {
            return GSON.fromJson(reader, dataClass);
        }
        catch (IOException e)
        {
            throw new RuntimeException(
                    "[DataReader] Failed to read: " + fullPath, e);
        }
    }

    /**
     * Reads a JSON file and deserializes it into a {@link List} of {@code T}.
     *
     * @param fileName  the JSON filename, e.g. {@code "users.json"}
     * @param dataClass the class of each element
     * @param <T>       the element type
     * @return a {@link List} of populated {@code T} instances
     */
    public static <T> List<T> readList(String fileName, Class<T> dataClass)
    {
        String fullPath = TEST_DATA_PATH + fileName;
        Type listType = TypeToken.getParameterized(List.class, dataClass).getType();
        try (FileReader reader = new FileReader(fullPath))
        {
            return GSON.fromJson(reader, listType);
        }
        catch (IOException e)
        {
            throw new RuntimeException(
                    "[DataReader] Failed to read: " + fullPath, e);
        }
    }

    /**
     * Serializes a Java object to its JSON string representation.
     * Useful for logging request bodies in Allure steps.
     *
     * @param object the object to serialize
     * @return JSON string
     */
    public static String toJson(Object object)
    {
        return GSON.toJson(object);
    }
}
