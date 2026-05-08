package com.czy.lab_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
public class BorrowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    @NotNull(message = "Device must not be null")
    private Device device;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "Borrower must not be null")
    private User borrower;

    @Size(max = 500, message = "Borrow reason must be at most 500 characters")
    @jakarta.validation.constraints.NotBlank(message = "Borrow reason must not be blank")
    private String borrowReason;

    @NotNull(message = "Borrow date must not be null")
    @Temporal(TemporalType.DATE)
    private Date borrowDate;

    @Temporal(TemporalType.DATE)
    private Date returnDate;

    @Enumerated(EnumType.STRING)
    private BorrowStatus status;
}
