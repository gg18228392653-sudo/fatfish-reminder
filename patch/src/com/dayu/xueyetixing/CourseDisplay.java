package com.dayu.xueyetixing;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class CourseDisplay {
    private CourseDisplay(){}
    static Hours hours(Course course,Config config){
        if(course.getCustom()!=null)return course.getCustom();
        if(config==null||config.getPeriods()==null||config.getPeriods().isEmpty())return null;
        int slot=Math.max(0,Math.min(course.getSlot(),config.getPeriods().size()-1));
        return config.getPeriods().get(slot);
    }
    public static List<Course> select(List<Course> courses,Config config,LocalTime now,int limit){
        List<Course> sorted=new ArrayList<Course>();
        if(courses==null||limit<=0)return sorted;
        for(Course c:courses)if(c!=null&&hours(c,config)!=null)sorted.add(c);
        sorted.sort((a,b)->hours(a,config).getStart().compareTo(hours(b,config).getStart()));
        int start=0;
        while(start<sorted.size()&&!now.isBefore(hours(sorted.get(start),config).getEnd()))start++;
        if(start==sorted.size())return new ArrayList<Course>();
        return new ArrayList<Course>(sorted.subList(start,Math.min(sorted.size(),start+limit)));
    }
}
