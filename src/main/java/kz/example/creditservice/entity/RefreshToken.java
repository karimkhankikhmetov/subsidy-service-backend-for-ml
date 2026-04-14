package kz.example.creditservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Сам токен — UUID v4, хранится как есть (не хэшируем, т.к. уже случайный) */
    @Column(nullable = false, unique = true, length = 36)
    private String token;

    /** БИН владельца */
    @Column(nullable = false, length = 12)
    private String userBin;

    /** Момент истечения */
    @Column(nullable = false)
    private Instant expiresAt;
}
