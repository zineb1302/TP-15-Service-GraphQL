package ma.projet.graph.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double montant;
    private String date;
    
    @Enumerated(EnumType.STRING)
    private TypeTransaction type;
    
    @ManyToOne
    @JoinColumn(name = "compte_id")
    private Compte compte;
    
    // Constructeur par défaut explicite pour JPA
    public Transaction() {
    }
    
    // Constructeur pour créer une transaction sans id
    public Transaction(Double montant, String date, TypeTransaction type, Compte compte) {
        this.montant = montant;
        this.date = date;
        this.type = type;
        this.compte = compte;
    }
}

