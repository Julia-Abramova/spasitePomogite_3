package org.example.parsers;

import java.io.File;
import org.example.model.RawMissionData;

public abstract class BaseMissionParser implements MissionParser {

    protected MissionParser next;

    @Override
    public void setNext(MissionParser next) {
        this.next = next;
    }

    @Override
    public final RawMissionData parse(File file) throws MissionParseException {
        if (canHandle(file)) {
            return doParse(file);
        }

        if (next != null) {
            return next.parse(file);
        }

        throw new MissionParseException("Неподдерживаемый формат файла: " + file.getName());
    }

    @Override
    public abstract boolean canHandle(File file);
    protected abstract RawMissionData doParse(File file) throws MissionParseException;
}
