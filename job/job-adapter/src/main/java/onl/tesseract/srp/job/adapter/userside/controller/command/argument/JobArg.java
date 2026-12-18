package onl.tesseract.srp.job.adapter.userside.controller.command.argument;

import onl.tesseract.commandBuilder.CommandArgument;
import onl.tesseract.commandBuilder.CommandArgumentBuilderSteps;
import onl.tesseract.commandBuilder.CommandArgumentException;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;

/** Résout et complète l'argument de commande désignant un métier par son nom. */
public class JobArg extends CommandArgument<Job> {

    public JobArg(String name) {
        super(name);
    }

    @Override
    public void define(CommandArgumentBuilderSteps.Parser<Job> builder) {
        builder.parser((input, context) -> getCatalog().findLoadedJob(new JobName(input))
                        .orElseThrow(() -> new CommandArgumentException("Métier " + input + " introuvable")))
                .tabCompleter((sender, partial) -> getCatalog().findAllJobs().stream()
                        .map(job -> job.jobName().value())
                        .toList());
    }

    private static JobCatalogService getCatalog() {
        return ServiceContainer.get(JobCatalogService.class);
    }
}
