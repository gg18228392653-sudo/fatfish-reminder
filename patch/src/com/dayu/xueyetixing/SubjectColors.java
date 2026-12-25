package com.dayu.xueyetixing;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

final class SubjectColors {
    private static final int[] LIGHT={0xFFDCE8FA,0xFFE6EACD,0xFFF6DDD5,0xFFE7DFF6,0xFFD5ECE4,0xFFF3E6C7,0xFFF2DDE8,0xFFD6EBF0,0xFFE8E0D4,0xFFDDE3F5,0xFFE1EDDA,0xFFF2DFCD,0xFFE3DAEB,0xFFD3E8DC,0xFFE7EBC5,0xFFF1DADB};
    private static final int[] DARK={0xFF233B5C,0xFF354128,0xFF51312D,0xFF3C3155,0xFF21483B,0xFF4D4023,0xFF512F43,0xFF23434C,0xFF453C32,0xFF2D3853,0xFF30462B,0xFF4D3928,0xFF44324C,0xFF244638,0xFF414626,0xFF4D3034};
    private static final int[] LIGHT_INK={0xFF284B7C,0xFF465329,0xFF80463B,0xFF59427D,0xFF285B4A,0xFF71551F,0xFF7A3B60,0xFF285665,0xFF62503D,0xFF3A4D7D,0xFF3D5A31,0xFF78502D,0xFF624374,0xFF285B44,0xFF555C23,0xFF7D4148};
    private static final int[] DARK_INK={0xFFDFEBFF,0xFFE3EDCA,0xFFFFE0D8,0xFFECE0FF,0xFFD2F3E4,0xFFFFECC4,0xFFFFDEEF,0xFFD2F1F8,0xFFF1E4D2,0xFFE0E8FF,0xFFDDF1D5,0xFFFFE5CC,0xFFF0DFF8,0xFFD5F2DF,0xFFEAF1C4,0xFFFFDFE1};
    private final Map<String,Integer> assigned=new LinkedHashMap<>();
    private final List<String> courses=new ArrayList<>();
    SubjectColors(StudyState data){
        TreeSet<String> names=new TreeSet<>();
        if(data!=null){for(Course course:data.getCourses()){String key=key(course.getName());if(!key.isEmpty()){names.add(key);if(!courses.contains(key))courses.add(key);}}
            for(Todo todo:data.getTodos()){String key=resolve(todo.getSubject());if(!key.isEmpty())names.add(key);}}
        boolean[] used=new boolean[LIGHT.length];
        for(String name:names){int index=(name.hashCode()&0x7fffffff)%LIGHT.length;int count=0;while(used[index]&&count++<LIGHT.length)index=(index+1)%LIGHT.length;used[index]=true;assigned.put(name,index);}
    }
    static String key(String value){return Normalizer.normalize(value==null?"":value,Normalizer.Form.NFKC).replaceAll("\\([^)]*\\)|\\[[^]]*\\]","").replaceAll("[\\s\\p{P}\\p{Cf}]+","");}
    private String resolve(String value){String name=key(value);if(courses.contains(name))return name;String best=null;for(String course:courses)if(!name.isEmpty()&&(course.startsWith(name)||name.startsWith(course))){if(best==null||course.length()<best.length())best=course;}return best==null?name:best;}
    int index(String name){String key=resolve(name);Integer index=assigned.get(key);return index==null?(key.hashCode()&0x7fffffff)%LIGHT.length:index;}
    int fill(String name,boolean dark){int index=index(name);return dark?DARK[index]:LIGHT[index];}
    int ink(String name,boolean dark){int index=index(name);return dark?DARK_INK[index]:LIGHT_INK[index];}
}
