package org.example.parsers;

import java.io.File;
import org.example.model.RawMissionData;

public interface MissionParser {
    RawMissionData parse(File file) throws MissionParseException;
    boolean canHandle(File file);
    void setNext(MissionParser next);
}
