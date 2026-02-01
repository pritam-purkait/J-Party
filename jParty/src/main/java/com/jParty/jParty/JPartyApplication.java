package com.jParty.jParty;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@SpringBootApplication
@Slf4j
public class JPartyApplication {

	public static void main(String[] args) {

		System.setProperty("java.awt.headless", "false");

		SpringApplication.run(JPartyApplication.class, args);
	}

	@Bean
	public CommandLineRunner displayStartupInfo() {
		return args -> {

			log.info("                🎵 PartyOn Started 🎵                    ");

			log.info("");
			log.info("🌐 Access the application at:");
			log.info("");
			log.info("   Local:   http://localhost:8080");

			String localIP = getLocalIPAddress();
			if (localIP != null) {
				log.info("   Network: http://{}:8080", localIP);
				log.info("");
				log.info("📱 Use the Network URL to access from other devices");
			}

			log.info("");
			log.info("⚡ Ready to stream audio!");
			log.info("════════════════════════════════════════════════════════════");
		};
	}

	private String getLocalIPAddress() {
		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
			while (interfaces.hasMoreElements()) {
				NetworkInterface iface = interfaces.nextElement();

				if (iface.isLoopback() || !iface.isUp()) {
					continue;
				}

				Enumeration<InetAddress> addresses = iface.getInetAddresses();
				while (addresses.hasMoreElements()) {
					InetAddress addr = addresses.nextElement();

					if (!addr.isLoopbackAddress() && addr.getAddress().length == 4) {
						return addr.getHostAddress();
					}
				}
			}
		} catch (Exception e) {
			log.error("Could not determine local IP address", e);
		}
		return null;
	}
}



