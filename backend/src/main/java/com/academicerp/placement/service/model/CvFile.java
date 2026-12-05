
package com.academicerp.placement.service.model;

public record CvFile(

        String filename,

        byte[] content

) {

    public CvFile {

        content = content.clone();
    }


    @Override
    public byte[] content() {

        return content.clone();
    }

}

