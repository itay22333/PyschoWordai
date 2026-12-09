package com.example.pyschowordai;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import java.util.ArrayList;
import java.util.List;

public final class StudyPlanJob extends JobService {
    private static final int ID = 61;
    static void schedule(Context context) {
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        if (scheduler.getPendingJob(ID) != null) return;
        scheduler.schedule(new JobInfo.Builder(ID, new ComponentName(context, StudyPlanJob.class))
                .setPeriodic(12 * 60 * 60 * 1000L).setPersisted(true).build());
    }
    @Override public boolean onStartJob(JobParameters params) {
        Thread worker = new Thread(() -> {
            try {
                FirebaseRepository repository = new FirebaseRepository(this);
                Users user = repository.currentUser();
                if (user != null) {
                    List<String> priority = new ArrayList<>();
                    for (Word word : repository.getDueWords(user.getUid())) {
                        if (priority.size() == 3) break;
                        priority.add(word.getWordText());
                    }
                    repository.saveStudyPlan(user.getUid(), priority);
                }
            } finally { jobFinished(params, false); }
        }, "study-plan");
        worker.start();
        return true;
    }
    @Override public boolean onStopJob(JobParameters params) { return false; }
}
