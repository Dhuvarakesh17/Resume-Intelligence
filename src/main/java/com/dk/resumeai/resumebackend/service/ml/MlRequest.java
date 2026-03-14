package com.dk.resumeai.resumebackend.service.ml;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MlRequest {
    @JsonProperty("resume_text")
    private String resumeText;
    @JsonProperty("job_description")
    private String jobDesc;

    public MlRequest() {
    }

    public MlRequest(String resumeText,String jobDesc) {
        this.resumeText = resumeText;
        this.jobDesc=jobDesc;

    }

    public String getResumeText() {
        return resumeText;
    }

    public String getJobDesc(){
        return jobDesc;
    }
}
