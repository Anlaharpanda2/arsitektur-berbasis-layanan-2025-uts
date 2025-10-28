package com.anla.uts.model;

import com.fasterxml.jackson.dataformat.xml.annotation.*;
import lombok.Data;

@Data
public class Hour {
    @JacksonXmlProperty(isAttribute = true)
    private String name;

    @JacksonXmlProperty(localName = "Activity")
    private Activity activity;

    @JacksonXmlProperty(localName = "Subject")
    private Subject subject;

    @JacksonXmlProperty(localName = "Activity_Tag")
    private ActivityTag activityTag;

    @JacksonXmlProperty(localName = "Students")
    private Students students;

    @JacksonXmlProperty(localName = "Room")
    private Room room;
}
