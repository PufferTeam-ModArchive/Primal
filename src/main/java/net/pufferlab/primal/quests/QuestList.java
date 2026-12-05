package net.pufferlab.primal.quests;

import java.util.*;

import net.pufferlab.primal.utils.BaseArrayList;
import net.pufferlab.primal.utils.IOUtils;

import org.jetbrains.annotations.NotNull;

import io.netty.buffer.ByteBuf;

public class QuestList extends BaseArrayList<QuestType> {

    public List<String> nameList = new ArrayList<>();
    public Set<QuestType> questSet = new HashSet<>();

    public QuestList() {}

    public void writeToBuffer(ByteBuf buf) {
        IOUtils.writeStringList(buf, this.getNames());
    }

    public void readFromBuffer(ByteBuf buf) {
        this.setNames(IOUtils.readStringList(buf));
    }

    public void setNames(List<String> names) {
        clear();
        for (String name : names) {
            add(QuestType.getQuest(name));
        }
    }

    public List<String> getNames() {
        return nameList;
    }

    @Override
    public boolean add(QuestType t) {
        if (t == null) throw new NullPointerException();
        nameList.add(t.name);
        questSet.add(t);
        return super.add(t);
    }

    @Override
    public QuestType remove(int index) {
        nameList.remove(index);
        QuestType type = super.remove(index);
        questSet.remove(type);
        return type;
    }

    @Override
    public boolean remove(Object o) {
        if (o instanceof QuestType quest) {
            nameList.remove(quest.name);
        }
        questSet.remove(o);
        return super.remove(o);
    }

    @Override
    public void clear() {
        nameList.clear();
        questSet.clear();
        super.clear();
    }

    @Override
    public boolean contains(Object o) {
        return questSet.contains(o);
    }

    @Override
    public boolean containsAll(@NotNull Collection<?> c) {
        return questSet.containsAll(c);
    }
}
