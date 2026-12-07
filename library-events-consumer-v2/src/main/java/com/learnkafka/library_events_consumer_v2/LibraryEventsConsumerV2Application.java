package com.learnkafka.library_events_consumer_v2;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LibraryEventsConsumerV2Application {

	public static void main(String[] args) {
		TimeZone.setDefault(
	            TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(LibraryEventsConsumerV2Application.class, args);
	}

}
