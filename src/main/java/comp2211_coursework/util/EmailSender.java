package comp2211_coursework.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import org.apache.commons.mail.*;

public class EmailSender {

	private static final String FROM_EMAIL = "ashiacolas2806@gmail.com";  // Change this
	private static final String PASSWORD = "xige oyfg gljy bxhw";  // Use an App Password

	/**
	 * This method ensures that the email sends to the recipient with the intended information
	 * @param recipient
	 * @param subject
	 * @param content
	 */
	public static void sendEmail(String recipient, String subject, String content) {
		try {
			Email email = new SimpleEmail();
			email.setHostName("smtp.gmail.com");  // Change for other providers
			email.setSmtpPort(587);
			email.setAuthenticator(new DefaultAuthenticator(FROM_EMAIL, PASSWORD));
			email.setStartTLSRequired(true);
			email.setFrom(FROM_EMAIL);
			email.setSubject(subject);
			email.setMsg(content);
			email.addTo(recipient);
			email.send();
			System.out.println("Email sent successfully!");
		} catch (EmailException e) {
			e.printStackTrace();
		}
	}

	/**
	 * The email will send with a preset template mainly used for whatever function in one case being an email sent for successful importing
	 * @param to
	 * @param templateName
	 * @param userName
	 */
	public static void sendEmailWithTemplate(String to, String templateName, String userName) {
		String templatePath = "src/main/resources/emailtemplates/" + templateName + ".txt";

		try {
			// Load email template
			String content = Files.lines(Paths.get(templatePath)).collect(Collectors.joining("\n"));
			content = content.replace("[User's Name]", userName); // Replace placeholder

			// Extract subject dynamically (first line of the template)
			String[] lines = content.split("\n", 2);
			String subject = lines[0].replace("SUBJECT: ", "").trim();
			String messageBody = lines.length > 1 ? lines[1].trim() : "";

			// Call sendEmail() immediately
			sendEmail(to, subject, messageBody);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}


}