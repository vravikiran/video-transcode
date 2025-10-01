package com.resolution.video.video.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.mediaconvert.MediaConvertClient;
import software.amazon.awssdk.services.mediaconvert.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Arrays;
import java.util.Collections;

@Service
public class MediaConvertService {
    Logger logger = LoggerFactory.getLogger(MediaConvertService.class);

    @Value("${aws.region}")
    private String region;

    @Value("${aws.s3.inputBucket}")
    private String inputBucket;

    @Value("${aws.s3.outputBucket}")
    private String outputBucket;

    @Value("${aws.mediaconvert.endpoint}")
    private String endpoint;

    @Value("${aws.mediaconvert.role}")
    private String roleArn;

    public void convertVideo(String inputFileName) {
        String inputS3Url = "s3://" + inputBucket + "/" + inputFileName;

        try (MediaConvertClient mcClient = MediaConvertClient.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(endpoint))
                .build()) {

            // 1️⃣ Define JobSettings with Input & AudioSelector
            JobSettings jobSettings = JobSettings.builder()
                    .inputs(
                            Input.builder()
                                    .fileInput(inputS3Url)
                                    .audioSelectors(Collections.singletonMap(
                                            "Audio Selector 1",
                                            AudioSelector.builder()
                                                    .defaultSelection(AudioDefaultSelection.DEFAULT)
                                                    .build()
                                    ))
                                    .build()
                    )
                    .outputGroups(
                            OutputGroup.builder()
                                    .name("File Group")
                                    .outputGroupSettings(
                                            OutputGroupSettings.builder()
                                                    .type(OutputGroupType.FILE_GROUP_SETTINGS)
                                                    .fileGroupSettings(
                                                            FileGroupSettings.builder()
                                                                    .destination("s3://" + outputBucket + "/")
                                                                    .build()
                                                    )
                                                    .build()
                                    )
                                    .outputs(Arrays.asList(
                                            buildOutput("1080p", 1920, 1080, 5000),
                                            buildOutput("720p", 1280, 720, 2500),
                                            buildOutput("2k", 2560, 1440, 8000),
                                            buildOutput("4k", 3840, 2160, 15000)
                                    ))
                                    .build()
                    )
                    .build();

            CreateJobRequest jobRequest = CreateJobRequest.builder()
                    .role(roleArn)
                    .settings(jobSettings)
                    .build();

            CreateJobResponse response = mcClient.createJob(jobRequest);
            logger.info("MediaConvert Job Created: {}", response.job().id());

        } catch (Exception e) {
            logger.error("exception occurred while converting the video :: {}", e.getMessage());
        }
    }

    // Helper method to build Output for a given resolution
    private Output buildOutput(String name, int width, int height, int bitrateKbps) {
        return Output.builder()
                .nameModifier("_" + name)
                .videoDescription(VideoDescription.builder()
                        .width(width)
                        .height(height)
                        .codecSettings(VideoCodecSettings.builder()
                                .codec(VideoCodec.H_264)
                                .h264Settings(H264Settings.builder()
                                        .bitrate(bitrateKbps * 1000)
                                        .rateControlMode(H264RateControlMode.CBR)
                                        .build())
                                .build())
                        .build())
                .audioDescriptions(AudioDescription.builder()
                        .audioSourceName("Audio Selector 1")  // maps to Input audio selector
                        .codecSettings(AudioCodecSettings.builder()
                                .codec(AudioCodec.AAC)
                                .aacSettings(AacSettings.builder()
                                        .bitrate(96000)
                                        .codingMode(AacCodingMode.CODING_MODE_2_0)
                                        .sampleRate(48000)
                                        .build())
                                .build())
                        .build())
                .containerSettings(ContainerSettings.builder()
                        .container(ContainerType.MP4)
                        .build())
                .build();
    }


}
