package uk.ac.cam.cl.dtg.isaac.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.cam.cl.dtg.isaac.dos.AbstractUserPreferenceManager;
import uk.ac.cam.cl.dtg.isaac.dos.users.EmailVerificationStatus;
import uk.ac.cam.cl.dtg.isaac.dos.users.Role;
import uk.ac.cam.cl.dtg.isaac.dto.SegueErrorResponse;
import uk.ac.cam.cl.dtg.isaac.dto.users.RegisteredUserDTO;
import uk.ac.cam.cl.dtg.segue.api.UsersFacade;
import uk.ac.cam.cl.dtg.segue.api.managers.UserAccountManager;
import uk.ac.cam.cl.dtg.segue.api.managers.UserAssociationManager;
import uk.ac.cam.cl.dtg.segue.api.monitors.IMisuseMonitor;
import uk.ac.cam.cl.dtg.segue.auth.exceptions.NoUserLoggedInException;
import uk.ac.cam.cl.dtg.segue.dao.ILogManager;
import uk.ac.cam.cl.dtg.segue.dao.schools.SchoolListReader;
import uk.ac.cam.cl.dtg.util.AbstractConfigLoader;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;

import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.createNiceMock;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.expectLastCall;
import static org.easymock.EasyMock.replay;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class UsersFacadeTest {

    private UserAccountManager userManager;
    private UsersFacade usersFacade;

    @BeforeEach
    public void setUp() {
        AbstractConfigLoader properties = createNiceMock(AbstractConfigLoader.class);
        userManager = createMock(UserAccountManager.class);
        ILogManager logManager = createNiceMock(ILogManager.class);
        UserAssociationManager userAssociationManager = createNiceMock(UserAssociationManager.class);
        IMisuseMonitor misuseMonitor = createNiceMock(IMisuseMonitor.class);
        AbstractUserPreferenceManager userPreferenceManager = createNiceMock(AbstractUserPreferenceManager.class);
        SchoolListReader schoolListReader = createNiceMock(SchoolListReader.class);

        usersFacade = new UsersFacade(properties, userManager, logManager, userAssociationManager,
                misuseMonitor, userPreferenceManager, schoolListReader);
    }

    @Test
    public void setAgeRestrictedStatus_allowsSelfForNonStaffUser() throws Exception {
        HttpServletRequest request = createMock(HttpServletRequest.class);
        RegisteredUserDTO currentUser = new RegisteredUserDTO();
        currentUser.setId(1L);
        currentUser.setRole(Role.STUDENT);

        expect(userManager.getCurrentRegisteredUser(request)).andReturn(currentUser);
        expect(userManager.getUserDTOById(1L)).andReturn(currentUser);
        userManager.updateUserEmailVerificationStatus(1L, EmailVerificationStatus.AGE_RESTRICTED);
        expectLastCall();

        replay(request, userManager);

        Response response = usersFacade.setUserEmailVerificationStatusAgeRestricted(request, 1L);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    public void setAgeRestrictedStatus_forbidsNonStaffFromUpdatingOtherUser() throws Exception {
        HttpServletRequest request = createMock(HttpServletRequest.class);
        RegisteredUserDTO currentUser = new RegisteredUserDTO();
        currentUser.setId(1L);
        currentUser.setRole(Role.STUDENT);

        expect(userManager.getCurrentRegisteredUser(request)).andReturn(currentUser);

        replay(request, userManager);

        Response response = usersFacade.setUserEmailVerificationStatusAgeRestricted(request, 2L);

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), response.getStatus());
    }

    @Test
    public void setAgeRestrictedStatus_allowsAdminToUpdateStudentUser() throws Exception {
        HttpServletRequest request = createMock(HttpServletRequest.class);

        RegisteredUserDTO adminUser = new RegisteredUserDTO();
        adminUser.setId(99L);
        adminUser.setRole(Role.ADMIN);

        RegisteredUserDTO targetUser = new RegisteredUserDTO();
        targetUser.setId(2L);
        targetUser.setRole(Role.STUDENT);

        expect(userManager.getCurrentRegisteredUser(request)).andReturn(adminUser);
        expect(userManager.getUserDTOById(2L)).andReturn(targetUser);
        userManager.updateUserEmailVerificationStatus(2L, EmailVerificationStatus.AGE_RESTRICTED);
        expectLastCall();

        replay(request, userManager);

        Response response = usersFacade.setUserEmailVerificationStatusAgeRestricted(request, 2L);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    public void setAgeRestrictedStatus_forbidsSettingNonStudentTarget() throws Exception {
        HttpServletRequest request = createMock(HttpServletRequest.class);

        RegisteredUserDTO adminUser = new RegisteredUserDTO();
        adminUser.setId(99L);
        adminUser.setRole(Role.ADMIN);

        RegisteredUserDTO targetUser = new RegisteredUserDTO();
        targetUser.setId(2L);
        targetUser.setRole(Role.TEACHER);

        expect(userManager.getCurrentRegisteredUser(request)).andReturn(adminUser);
        expect(userManager.getUserDTOById(2L)).andReturn(targetUser);

        replay(request, userManager);

        Response response = usersFacade.setUserEmailVerificationStatusAgeRestricted(request, 2L);

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), response.getStatus());
        assertEquals("Only student accounts can be marked as age restricted.",
                ((SegueErrorResponse) response.getEntity()).getErrorMessage());
    }

    @Test
    public void setAgeRestrictedStatus_returnsUnauthorizedWhenNotLoggedIn() throws Exception {
        HttpServletRequest request = createMock(HttpServletRequest.class);

        expect(userManager.getCurrentRegisteredUser(request)).andThrow(new NoUserLoggedInException());

        replay(request, userManager);

        Response response = usersFacade.setUserEmailVerificationStatusAgeRestricted(request, 1L);

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), response.getStatus());
    }
}


