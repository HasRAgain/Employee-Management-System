/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Timestamp;
/**
 *
 * @author Lenovo
 */
/** Model data pengiriman deliverable (tabel deliverables). */
public class Deliverable {

    private long deliverableId;
    private Integer projectId;
    private String projectName;
    private String submittedBy;
    private String developerName;
    private String submittedTo;
    private String pmName;
    private Timestamp submittedAt;
    private String description;

    public long getDeliverableId() { return deliverableId; }
    public void setDeliverableId(long deliverableId) { this.deliverableId = deliverableId; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(String submittedBy) { this.submittedBy = submittedBy; }

    public String getDeveloperName() { return developerName; }
    public void setDeveloperName(String developerName) { this.developerName = developerName; }

    public String getSubmittedTo() { return submittedTo; }
    public void setSubmittedTo(String submittedTo) { this.submittedTo = submittedTo; }

    public String getPmName() { return pmName; }
    public void setPmName(String pmName) { this.pmName = pmName; }

    public Timestamp getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Timestamp submittedAt) { this.submittedAt = submittedAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}