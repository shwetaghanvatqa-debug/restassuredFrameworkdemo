package Utils;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
public class configReader {

        private static Properties prop;

        // Load properties file
        public static void loadProperties() {

            try {
                FileInputStream fis = new FileInputStream(
                        "src/test/resources/config.properties"
                );

                prop = new Properties();
                prop.load(fis);

                fis.close();

            } catch (IOException e) {
                throw new RuntimeException(
                        "Unable to load config.properties file", e
                );
            }
        }

        // Get property value
        public static String getProperty(String key) {

            if (prop == null) {
                loadProperties();
            }

            return prop.getProperty(key);
        }
    }








