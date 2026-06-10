package models;

/**
 * UserModel — POJO representing a user account.
 *
 * <p>Field names match the API form-data parameter names exactly
 * so GSON can serialize/deserialize without any custom mapping.</p>
 *
 * @author ASMahrous
 */
public class UserModel
{
    public String name;
    public String email;
    public String password;
    public String title;           // "Mr" or "Mrs"
    public String birth_date;      // e.g. "10"
    public String birth_month;     // e.g. "5"
    public String birth_year;      // e.g. "1995"
    public String firstname;
    public String lastname;
    public String company;
    public String address1;
    public String address2;
    public String country;
    public String zipcode;
    public String state;
    public String city;
    public String mobile_number;

    // ── Constructors ──────────────────────────────────────────────────────

    /** No-arg constructor required by GSON. */
    public UserModel() {}

    /**
     * Minimal constructor for login/verify tests that only need email + password.
     *
     * @param email    the user's email address
     * @param password the user's password
     */
    public UserModel(String email, String password)
    {
        this.email    = email;
        this.password = password;
    }

    @Override
    public String toString()
    {
        return "UserModel{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", firstname='" + firstname + '\'' +
                ", lastname='" + lastname + '\'' +
                ", country='" + country + '\'' +
                '}';
    }
}
