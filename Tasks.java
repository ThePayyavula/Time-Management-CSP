public Tasks {
    private String taskName;
    private String description;
    private LocalDate dueDate;
    private int priority;
    private double hoursRequired;
    private boolean isCompleted;
    private boolean isOverdue;
    private LocalTime startTime[100];
    private LocalTime endTime[100];

    public Tasks(String taskName, String description, LocalDate dueDate, int priority, double hoursRequired) {
        this.taskName = taskName;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.hoursRequired = hoursRequired;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public int getPriority() {
        return priority;
    }

    public double getHoursRequired() {
        return hoursRequired;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public boolean isOverdue() {
        return isOverdue;
    }

    public LocalTime[] getStartTime() {
        return startTime;
    }

    public LocalTime[] getEndTime() {
        return endTime;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setHoursRequired(double hoursRequired) {
        this.hoursRequired = hoursRequired;
    }
}