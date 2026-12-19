package de.davelee.trams.server;

//import com.netflix.discovery.EurekaClient;
import de.davelee.trams.server.service.FileSystemStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * This class starts the Trams Server application using Spring Boot.
 * @author Dave Lee
 */
@SpringBootApplication
public class TramsServerApplication {

    /*@Autowired
    @Lazy
    private EurekaClient eurekaClient;*/

    @Value("${spring.application.name}")
    private String appName;

    /**
     * Main method to start the application.
     *
     * @param args a <code>String</code> array of arguments which are not read by the application at present.
     */
    public static void main(final String[] args) {
        SpringApplication.run(TramsServerApplication.class, args);
    }

    /**
	 * This method deletes all files currently located in the specified upload directory for the application and/or creates this file.
	 * @param fileSystemStorageService a <code>FileSystemStorageStorage</code> object which performs the actual processing.
	 * @return a <code>CommandLineRunner</code> object which does the processing.
	 */
	@Bean
	CommandLineRunner init(final FileSystemStorageService fileSystemStorageService) {
		return (args) -> {
			fileSystemStorageService.deleteAll();
			fileSystemStorageService.init();
		};
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**").allowedOrigins("*");
			}
		};
	}

}
