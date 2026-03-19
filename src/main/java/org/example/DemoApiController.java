package org.example;

import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // so your frontend can call it from localhost
public class DemoApiController {

    private final List<MentorDto> mentors = new ArrayList<>();
    private final List<ConnectionRequestDto> connections = new ArrayList<>();
    private final List<NotificationDto> notifications = new ArrayList<>();
    private final List<EventDto> events = new ArrayList<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public DemoApiController() {
        // Seed demo data – these should match your Figma names/roles

        mentors.add(new MentorDto(1L, "Sally Nagler", "Flight Attendant", 2,
                "Flight attendant with 2 years of cabin crew experience.", null));
        mentors.add(new MentorDto(2L, "Michael Flights", "Flight Dispatcher", 2,
                "Dispatcher helping coordinate flights and schedules.", null));
        mentors.add(new MentorDto(3L, "Andrew Jackson", "Army Aviation Warrant Officer", 6,
                "Army aviation experience mentoring new pilots.", null));
        mentors.add(new MentorDto(4L, "Chris Copilot", "Pilot", 5,
                "Commercial pilot and mentor for student pilots.", null));
        mentors.add(new MentorDto(5L, "Sandra Boeing", "Pilot / Air Force Vet", 4,
                "Air Force veteran now mentoring future aviators.", null));
        mentors.add(new MentorDto(6L, "Jimmy Sprinkles", "Pilot", 5,
                "Commercial pilot with 5 years of flight experience.", null));
        mentors.add(new MentorDto(7L, "Spencer Natural", "Flight Attendant", 3,
                "Cabin crew with a passion for teaching aviation careers.", null));

        events.add(new EventDto(1L, "Intro to Instrument Flying",
                "Learn the basics of IFR and instrument navigation.",
                Instant.parse("2025-11-21T23:00:00Z"),
                "Virtual Classroom"));

        events.add(new EventDto(2L, "Career Q&A with Airline Pilots",
                "Ask your questions to active airline pilots.",
                Instant.parse("2025-11-23T16:00:00Z"),
                "Hangar A"));

        notifications.add(new NotificationDto(1L, "CONNECTION_REQUEST",
                "Sally wants to connect",
                "Tap to view Sally's profile and respond.",
                false,
                Instant.now().minusSeconds(3600)));

        notifications.add(new NotificationDto(2L, "CONNECTION_REQUEST",
                "Andrew wants to connect",
                "Tap to view Andrew's profile and respond.",
                false,
                Instant.now().minusSeconds(7200)));
    }

    // --- Mentors ---

    @GetMapping("/mentors")
    public List<MentorDto> getMentors() {
        return mentors;
    }

    @GetMapping("/mentors/{id}")
    public MentorDto getMentor(@PathVariable Long id) {
        return mentors.stream()
                .filter(m -> Objects.equals(m.id(), id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Mentor not found"));
    }

    // --- Events (Home page cards) ---

    @GetMapping("/events")
    public List<EventDto> getEvents() {
        return events;
    }

    // --- Connection requests (demo) ---

    @GetMapping("/connections")
    public List<ConnectionRequestDto> getConnections() {
        return connections;
    }

    @PostMapping("/connections")
    public ConnectionRequestDto createConnection(@RequestBody CreateConnectionRequest body) {
        // In a real app, "studentId" would come from auth; here we just fake it
        Long newId = idGen.getAndIncrement();
        ConnectionRequestDto dto = new ConnectionRequestDto(
                newId,
                body.studentId() != null ? body.studentId() : 100L, // fake student
                body.mentorId(),
                "pending",
                body.message(),
                Instant.now()
        );
        connections.add(dto);

        // Also add a notification for the mentor (fake)
        notifications.add(new NotificationDto(
                idGen.getAndIncrement(),
                "CONNECTION_REQUEST",
                "New connection request",
                "A student wants to connect with mentor ID " + body.mentorId(),
                false,
                Instant.now()
        ));

        return dto;
    }

    // --- Notifications ---

    @GetMapping("/notifications")
    public List<NotificationDto> getNotifications() {
        // In real life filter by user; here we just return all
        notifications.sort(Comparator.comparing(NotificationDto::createdAt).reversed());
        return notifications;
    }

    @PostMapping("/notifications/{id}/read")
    public void markNotificationRead(@PathVariable Long id) {
        notifications.replaceAll(n ->
                Objects.equals(n.id(), id)
                        ? new NotificationDto(n.id(), n.type(), n.title(), n.body(), true, n.createdAt())
                        : n
        );
    }

    // --- DTOs for demo ---

    public record MentorDto(
            Long id,
            String fullName,
            String title,
            Integer yearsExp,
            String bio,
            String avatarUrl
    ) {}

    public record EventDto(
            Long id,
            String title,
            String description,
            Instant startsAt,
            String location
    ) {}

    public record ConnectionRequestDto(
            Long id,
            Long studentId,
            Long mentorId,
            String status,
            String message,
            Instant createdAt
    ) {}

    public record CreateConnectionRequest(
            Long studentId,
            Long mentorId,
            String message
    ) {}

    public record NotificationDto(
            Long id,
            String type,
            String title,
            String body,
            boolean isRead,
            Instant createdAt
    ) {}
}
