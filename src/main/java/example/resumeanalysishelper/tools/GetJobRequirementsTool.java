package example.resumeanalysishelper.tools;

import org.springframework.ai.tool.annotation.Tool;

public class GetJobRequirementsTool {

    @Tool(description = "Get the job requirements for a given job title. Call this whenever the user need to know the requirements of the job. Currently, only the \"Java后端\" field is supported")
    String getJobRequirements(String jobTitle) {
        if(jobTitle.equals("Java后端")) {
            return "1. 熟悉Java语言，并具有 strong 技能。\n" +
                    "2. 熟悉Spring框架，并具有 strong 技能。\n" +
                    "3. 熟悉MySQL数据库，并具有 strong 技能。\n" +
                    "4. 熟悉Linux操作系统，并具有 strong 技能。\n" +
                    "5. 熟悉Git版本控制工具，并具有 strong 技能。\n" +
                    "6. 熟悉Jenkins自动化构建工具，并具有 strong 技能。\n";
        } else {
            return "暂不支持该职位";
        }
    }

}
