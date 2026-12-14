package com.travelready.framework;

import java.util.HashMap;
import java.util.Map;

import com.travelready.controller.ChecklistController;
import com.travelready.controller.Controller;
import com.travelready.controller.TransferController;
import com.travelready.controller.MemberInfoController;
import com.travelready.controller.MemberLoginController;
import com.travelready.controller.MemberLogoutController;
import com.travelready.controller.MemberSignupController;
import com.travelready.controller.TravelDeleteController;
import com.travelready.controller.TravelDetailController;
import com.travelready.controller.TravelListController;
import com.travelready.controller.TravelUpdateController;
import com.travelready.controller.TravelWriteController;
import com.travelready.service.ChecklistService;
import com.travelready.service.MemberService;
import com.travelready.service.TravelService;

public final class HandlerMapping {
    private final Map<String, Map<String, Controller>> mappings = new HashMap<>();

    public HandlerMapping() {
        MemberService memberService = new MemberService();
        MemberSignupController signup = new MemberSignupController(memberService);
        MemberLoginController login = new MemberLoginController(memberService);
        TravelService travelService = new TravelService();
        TravelWriteController travelWrite = new TravelWriteController(travelService);
        ChecklistService checklistService = new ChecklistService();
        TravelUpdateController travelUpdate = new TravelUpdateController(travelService);
        TravelDetailController travelDetail = new TravelDetailController(travelService, checklistService);

        ChecklistController checklist = new ChecklistController(checklistService, travelDetail);
        TransferController transfer = new TransferController();
        mappings.put("/checklist/copy.do", Map.of("GET", transfer::handle, "POST", transfer::handle));
        mappings.put("/post/list.do", Map.of("GET", transfer::handle));
        mappings.put("/post/detail.do", Map.of("GET", transfer::handle));
        mappings.put("/post/write.do", Map.of("GET", transfer::handle, "POST", transfer::handle));
        mappings.put("/post/copy.do", Map.of("POST", transfer::handle));

        // 같은 URL의 GET과 POST를 서로 다른 처리에 연결한다.
        mappings.put("/member/signup.do", Map.of("GET", signup::showForm, "POST", signup::submit));
        mappings.put("/member/login.do", Map.of("GET", login::showForm, "POST", login::submit));
        mappings.put("/member/logout.do", Map.of("POST", new MemberLogoutController()));
        mappings.put("/member/info.do", Map.of("GET", new MemberInfoController(memberService)));
        mappings.put("/travel/list.do", Map.of("GET", new TravelListController(travelService)));
        mappings.put("/travel/write.do", Map.of("GET", travelWrite::showForm, "POST", travelWrite::submit));
        mappings.put("/travel/detail.do", Map.of("GET", travelDetail));
        mappings.put("/travel/update.do", Map.of("GET", travelUpdate::showForm, "POST", travelUpdate::submit));
        mappings.put("/travel/delete.do", Map.of("POST", new TravelDeleteController(travelService, travelDetail)));
        mappings.put("/checklist/add.do", Map.of("POST", checklist::add));
        mappings.put("/checklist/check.do", Map.of("POST", checklist::setChecked));
        mappings.put("/checklist/delete.do", Map.of("POST", checklist::delete));
    }

    public Map<String, Controller> getMethods(String uri) {
        return mappings.get(uri);
    }
}
