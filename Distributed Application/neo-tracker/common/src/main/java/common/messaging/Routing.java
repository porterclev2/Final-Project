package common.messaging;

public final class Routing {

    public static final String EXCHANGE = "neo.events";
    public static final String DEAD_LETTER_EXCHANGE = "neo.dlx";
    public static final String TASK_QUEUE = "telescope.tasks";
    public static final String POLL_REQUESTED = "poll.requested";
    public static final String OBJECT_DETECTED = "object.detected";
    public static final String OBJECT_ASSESSED = "object.assessed";
    public static final String OBSERVATION_REQUESTED = "observation.requested";
    public static final String OBSERVATION_STARTED = "observation.started";
    public static final String OBSERVATION_COMPLETED = "observation.completed";
    public static final String TASK_STATUS = "task.status";
    public static final String TELESCOPE_STATUS = "telescope.status";
}
