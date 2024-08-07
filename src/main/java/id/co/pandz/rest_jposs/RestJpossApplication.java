package id.co.pandz.rest_jposs;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RestJpossApplication {

	public static void main(String[] args) {
		Q2 appServer = new Q2(new String[] {"-r"});
		appServer.start();
		System.out.println("ISO8583 server started...");
	}

}
