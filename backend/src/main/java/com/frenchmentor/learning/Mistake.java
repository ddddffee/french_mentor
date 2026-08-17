package com.frenchmentor.learning;

import com.frenchmentor.course.KnowledgePoint;
import com.frenchmentor.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "mistakes")
public class Mistake {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learning_record_id", nullable = false)
    private LearningRecord learningRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_point_id")
    private KnowledgePoint knowledgePoint;

    @Column(nullable = false, length = 80)
    private String errorType;

    @Column(columnDefinition = "text")
    private String originalText;

    @Column(columnDefinition = "text")
    private String correctText;

    @Column(nullable = false, columnDefinition = "text")
    private String explanation;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LearningRecord getLearningRecord() { return learningRecord; }
    public void setLearningRecord(LearningRecord learningRecord) { this.learningRecord = learningRecord; }
    public KnowledgePoint getKnowledgePoint() { return knowledgePoint; }
    public void setKnowledgePoint(KnowledgePoint knowledgePoint) { this.knowledgePoint = knowledgePoint; }
    public String getErrorType() { return errorType; }
    public void setErrorType(String errorType) { this.errorType = errorType; }
    public String getOriginalText() { return originalText; }
    public void setOriginalText(String originalText) { this.originalText = originalText; }
    public String getCorrectText() { return correctText; }
    public void setCorrectText(String correctText) { this.correctText = correctText; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public Instant getCreatedAt() { return createdAt; }
}
