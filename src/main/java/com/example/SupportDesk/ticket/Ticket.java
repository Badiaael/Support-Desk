package com.example.SupportDesk.ticket;

import java.time.Instant;
import com.example.SupportDesk.client.Client;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name="ticket")
public class Ticket {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //un client peut avoir plusieur tickets
    @JoinColumn (name = "client_id", nullable = false)   //JPA gère la cle etrangere 
    private Client client;

    @Column(nullable = false , length = 100)
    private String application ; 

    @Column(nullable = false , length = 120 , updatable = false)
    private String title;

    @Column(nullable = false , columnDefinition = "text")
    private String description ;
    
    @Column(name="steps_to_reproduce" , columnDefinition = "text")
    private String stepsToReproduce ;

    @Column (columnDefinition = "text")
    private String impact ;

    @Enumerated (EnumType.STRING)
    @Column (nullable=false , length = 2 , updatable = false)
    private Priority priority;

    @Enumerated (EnumType.STRING)
    @Column(nullable=false , length = 30)
    private Status status = Status.NEW ;

    @Column (name="created_at", nullable=false, updatable = false)
    private Instant createdAt;

    @Column (name="due_at")
    private Instant dueAt;

    @Column (name="resolved_at")
    private Instant resolvedAt ;

    protected Ticket (){}
    public Ticket(Client client, String application, String title, String description, String stepsToReproduce, String impact, Priority priority, Instant now) {
        this.client = client;
        this.application = application;
        this.title = title;
        this.description = description;
        this.stepsToReproduce = stepsToReproduce;
        this.impact = impact;
        this.priority = priority;
        this.createdAt = now;
        this.dueAt = priority.dueAt(now).orElse(null);
    }

    public Long getId() { return id; }
    public Client getClient() { return client; }
    public String getApplication() { return application; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStepsToReproduce() { return stepsToReproduce; }
    public String getImpact() { return impact; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDueAt() { return dueAt; }
    public Instant getResolvedAt() { return resolvedAt; }

    //methode pour verifier si une ticket est overdue or not 
    public boolean isOverdue(Instant now) {
        boolean open = status != Status.RESOLVED && status != Status.CLOSED;
        return open && dueAt != null && now.isAfter(dueAt);
    }

    public void changeStatus(Status target , Instant now){
        if(!status.canTransitionTo(target)){
            throw new InvalidTransitionException(status, target);
        }
        if(target == Status.RESOLVED){
            this.resolvedAt = now ;
        }else if (status == Status.RESOLVED && target == Status.IN_PROGRESS){
            this.resolvedAt = null;
        }

        this.status = target ;
    }

}
