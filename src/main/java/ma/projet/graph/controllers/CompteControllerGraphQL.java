package ma.projet.graph.controllers;

import ma.projet.graph.dto.CompteRequest;
import ma.projet.graph.dto.TransactionRequest;
import ma.projet.graph.entities.Compte;
import ma.projet.graph.entities.Transaction;
import ma.projet.graph.entities.TypeTransaction;
import ma.projet.graph.repositories.CompteRepository;
import ma.projet.graph.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
public class CompteControllerGraphQL {
    @Autowired
    private CompteRepository compteRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @QueryMapping
    public List<Compte> allComptes(){
        return compteRepository.findAll();
    }
    
    @QueryMapping
    public Compte compteById(@Argument Long id){
        Compte compte = compteRepository.findById(id).orElse(null);
        if(compte == null) throw new RuntimeException(String.format("Compte %s not found", id));
        else return compte;
    }
    
    @MutationMapping
    public Compte saveCompte(@Argument("compte") CompteRequest compteRequest){
        // Conversion de la date String vers Date
        Date dateCreation = null;
        if (compteRequest.getDateCreation() != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
                dateCreation = sdf.parse(compteRequest.getDateCreation());
            } catch (ParseException e) {
                // Si le format ne correspond pas, essayer un autre format
                try {
                    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
                    dateCreation = sdf2.parse(compteRequest.getDateCreation());
                } catch (ParseException e2) {
                    throw new RuntimeException("Format de date invalide: " + compteRequest.getDateCreation());
                }
            }
        }
        
        // Créer le compte avec le constructeur
        Compte compte = new Compte(
            compteRequest.getSolde() != null ? compteRequest.getSolde() : 0.0,
            dateCreation,
            compteRequest.getType()
        );
        
        return compteRepository.save(compte);
    }
    
    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count(); 
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;
        
        return Map.of(
            "count", count,
            "sum", sum,
            "average", average
        );
    }
    
    @MutationMapping
    public Transaction addTransaction(@Argument("transaction") TransactionRequest transactionRequest) {
        Compte compte = compteRepository.findById(transactionRequest.getCompteId())
            .orElseThrow(() -> new RuntimeException("Compte not found"));
        Transaction transaction = new Transaction(
            transactionRequest.getMontant(),
            transactionRequest.getDate(),
            transactionRequest.getType(),
            compte
        );
        transactionRepository.save(transaction);
        return transaction;
    }
    
    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = compteRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Compte not found"));
        return transactionRepository.findByCompte(compte);
    }
    
    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }
    
    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of(
            "count", count,
            "sumDepots", sumDepots,
            "sumRetraits", sumRetraits
        );
    }
    
}

