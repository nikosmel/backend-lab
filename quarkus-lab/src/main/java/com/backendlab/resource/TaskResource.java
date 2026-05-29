package com.backendlab.resource;

import com.backendlab.model.Task;
import com.backendlab.service.TaskService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Objects;

@Path("/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TaskResource {

    private static final Logger LOG = Logger.getLogger(TaskResource.class);

    @Inject
    TaskService taskService;

    @GET
    @RolesAllowed({"admin", "user"})
    public List<Task> getAll() {
        LOG.debug("GET /tasks");
        return taskService.findAll();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "user"})
    public Response getById(@PathParam("id") Long id) {
        LOG.debugf("GET /tasks/%d", id);
        Task task = taskService.findById(id);
        return Objects.nonNull(task)
                ? Response.ok(task).build()
                : Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    @RolesAllowed("admin")
    public Response create(Task task) {
        LOG.debugf("POST /tasks title='%s'", task.title);
        Task created = taskService.create(task);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("admin")
    public Response update(@PathParam("id") Long id, Task task) {
        LOG.debugf("PUT /tasks/%d", id);
        Task updated = taskService.update(id, task);
        return Objects.nonNull(updated)
                ? Response.ok(updated).build()
                : Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("admin")
    public Response delete(@PathParam("id") Long id) {
        LOG.debugf("DELETE /tasks/%d", id);
        if (taskService.delete(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
